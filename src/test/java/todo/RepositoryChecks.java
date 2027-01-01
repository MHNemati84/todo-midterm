package todo;

import java.io.*;
import java.time.*;
import java.util.*;
import todo.cli.Cli;
import todo.model.*;
import todo.repository.*;
import todo.repository.memory.*;
import todo.service.*;
import todo.error.DataAccessException;

final class RepositoryChecks {
    private int checks;

    private void check(boolean ok) {
        if (!ok) throw new AssertionError("Repository check " + (checks + 1));
        checks++;
    }

    private void fails(Runnable action) {
        try { action.run(); }
        catch (DataAccessException failure) { check(true); return; }
        throw new AssertionError("Expected a storage failure");
    }

    void run() throws IOException {
        var users = new MemoryUsers();
        var lists = new MemoryLists();
        var tasks = new MemoryTasks();
        check(users.findByName("u").isEmpty());
        check(lists.find(1).isEmpty() && lists.byOwner(1).isEmpty());
        check(tasks.find(1).isEmpty() && tasks.byList(1).isEmpty());
        var auth = new AuthService(users);
        auth.register("u","12345678");
        auth.login("u","12345678");
        fails(() -> users.insert(users.findByName("u").orElseThrow()));
        check(users.nextId() == 2);
        var list = new TaskList(1,1,new ListName("test"));
        lists.insert(list);
        fails(() -> lists.insert(new TaskList(2,1,list.name())));
        check(lists.nextId() == 2 && lists.byOwner(1).equals(List.of(list)));
        var task = Task.open(1,1,"x","1","",LocalDate.of(2028,1,1));
        tasks.insert(task);
        var snapshot = tasks.byList(1);
        fails(() -> tasks.insert(task));
        fails(() -> tasks.update(new Task(1,2,task.title(),task.priority(),task.due(),true)));
        check(tasks.nextId() == 2 && tasks.find(1).orElseThrow().equals(task));
        tasks.update(task.changeStatus(true));
        check(!snapshot.get(0).done());
        try { snapshot.clear(); throw new AssertionError("Mutable snapshot"); }
        catch (UnsupportedOperationException expected) { check(true); }
        fails(() -> lists.delete(9));
        fails(() -> tasks.delete(9));

        TaskReader broken = id -> { throw new DataAccessException("private detail"); };
        var service = new ListService(lists,broken,auth);
        fails(service::all);
        fails(() -> service.delete(1));
        check(lists.find(1).isPresent());
        var in = new BufferedReader(new StringReader("5\n0\n"));
        var out = new StringWriter();
        var suite = new Services(auth,service,new TaskService(tasks,auth,service,Clock.systemUTC()));
        new Cli(suite,in,new PrintWriter(out,true),in::readLine).run();
        check(out.toString().contains("خطا در دسترسی به داده‌ها"));
        check(!out.toString().contains("مورد یافت نشد") && !out.toString().contains("private detail"));
        System.out.println("REPOSITORY PASS: " + checks);
    }
}

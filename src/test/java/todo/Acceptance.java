package todo;

import java.io.*;
import java.time.*;
import java.util.*;
import todo.cli.Cli;
import todo.model.*;
import todo.service.*;

/** The same black-box checks run against both implementations, without sleeps. */
public final class Acceptance {
    private static int checks, last;
    private static final String PASS = "abc12345";
    private static final String MISSING = "مورد یافت نشد";
    private static final String FIRST = "2028-02-28";

    private static final class TestClock extends Clock {
        private Instant now = Instant.parse(FIRST + "T12:00:00Z");
        public Instant instant() { return now; }
        public ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(ZoneId zone) { return Clock.fixed(now, zone); }
        void advance(int days) { now = now.plus(Duration.ofDays(days)); }
    }

    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("Check " + (checks + 1));
        checks++;
    }

    private static void rejects(Runnable action, String message) {
        try { action.run(); }
        catch (Rule ex) {
            check(message == null || ex.getMessage().equals(message));
            return;
        }
        throw new AssertionError("Expected rejection at " + (checks + 1));
    }

    private static void pass(String group) {
        System.out.printf(java.util.Locale.ROOT, "PASS  %-20s %d%n", group, checks - last);
        last = checks;
    }

    public static void main(String[] args) throws IOException {
        TestClock clock = new TestClock();
        Services services = Bootstrap.create(clock);
        var a = services.auth();
        var l = services.lists();
        var t = services.tasks();
        rejects(() -> a.register("  ", PASS), null);
        rejects(() -> a.register("a", null), null);
        rejects(() -> a.register("a", "1234567"), null);
        rejects(() -> a.register("a", "        "), null);
        a.register("  a  ", PASS);
        rejects(() -> a.register("a", "abcdefgh"), null);
        a.register("b", PASS);
        check(!a.signedIn());
        pass("01 Register");

        rejects(() -> a.login("a", "wrongpass"), null);
        rejects(() -> a.login("c", PASS), null);
        check(!a.signedIn());
        a.login(" a", PASS);
        check(a.signedIn());
        pass("02 Login");

        a.logout();
        check(!a.signedIn());
        for (Runnable action : List.<Runnable>of(
                () -> l.create("x"), l::all, () -> l.delete(1),
                () -> t.add(1,"a","1",""), () -> t.all(1),
                () -> t.edit(1,new Change("x",null,null)), () -> t.status(1,true),
                () -> t.delete(1,true), t::overdue)) rejects(action, "ابتدا وارد حساب شوید.");
        pass("03 Logout");

        a.login("a", PASS);
        check(l.all().isEmpty());
        rejects(() -> l.create(" \u00a0 "), null);
        rejects(() -> l.create("x".repeat(41)), null);
        long work = l.create("  W ").id();
        rejects(() -> l.create(" W"), null);
        long home = l.create("x".repeat(40)).id();
        check(home != work);
        pass("04 Create list");

        check(l.all().size() == 2);
        check(l.all().get(0).equals(new ListService.Summary(work,"W",0)));
        check(l.all().get(1).remaining() == 0);
        pass("05 List summaries");

        long temp = l.create("temp").id();
        long item = t.add(temp,"a","1","").id();
        rejects(() -> l.delete(temp), null);
        t.status(item,true);
        rejects(() -> l.delete(temp), null);
        check(t.get(item).done());
        t.delete(item,true);
        l.delete(temp);
        rejects(() -> l.delete(temp), MISSING);
        check(l.all().size() == 2);
        pass("06 Delete list");

        rejects(() -> t.add(work," ","1",""), null);
        rejects(() -> t.add(work,"a".repeat(81),"2",""), null);
        rejects(() -> t.add(work,"a","4",""), null);
        for (String date : List.of("2028-02-27","2029-02-29","2028-04-31","2028-2-29","bad"))
            rejects(() -> t.add(work,"a","1",date), null);
        check(t.all(work).isEmpty());
        Task one = t.add(work,"  آزمون ","کم",FIRST);
        Task two = t.add(home,"b","2","2028-02-29");
        Task three = t.add(work,"آزمون","3","2028-02-29");
        Task four = t.add(work,"💡".repeat(80),"۱","");
        check(!one.done() && one.title().value().equals("آزمون"));
        check(one.id() != three.id() && one.title().equals(three.title()));
        check(four.due().isEmpty() && three.priority() == Priority.HIGH);
        check(t.overdue().isEmpty());
        pass("07 Add task");

        check(t.all(work).equals(List.of(one,three,four)));
        check(t.all(home).equals(List.of(two)));
        rejects(() -> t.all(-1), MISSING);
        pass("08 Show tasks");

        for (Change c : List.of(new Change(" ","2",null), new Change("x","?",""),
                new Change("x","3","2028-02-27"), new Change("x","3","2030-02-29"))) {
            rejects(() -> t.edit(one.id(),c), null);
            check(t.get(one.id()).equals(one));
        }
        Task edited = t.edit(four.id(),new Change("  new ","زیاد",FIRST));
        check(edited.title().value().equals("new") && edited.priority() == Priority.HIGH);
        check(edited.due().isPresent());
        check(t.edit(four.id(),new Change(null,null,"")).due().isEmpty());
        t.status(four.id(),true);
        rejects(() -> t.edit(four.id(),new Change("x",null,null)), null);
        check(t.get(four.id()).title().value().equals("new"));
        pass("09 Atomic edit");

        rejects(() -> t.status(four.id(),true), null);
        check(l.all().get(0).remaining() == 2);
        check(!t.status(four.id(),false).done());
        rejects(() -> t.status(four.id(),false), null);
        check(l.all().get(0).remaining() == 3);
        pass("10 Change status");

        check(!t.delete(four.id(),false));
        check(t.get(four.id()).title().value().equals("new"));
        check(t.delete(four.id(),true));
        rejects(() -> t.get(four.id()), MISSING);
        Task done = t.add(home,"done","1",FIRST);
        t.status(done.id(),true);
        check(!t.delete(done.id(),false) && t.get(done.id()).done());
        check(t.delete(done.id(),true));
        pass("11 Delete task");

        t.status(t.add(home,"finished","2",FIRST).id(),true);
        t.add(home,"today","2","2028-03-01");
        t.add(home,"future","2","2028-03-02");
        t.add(home,"no date","2","");
        clock.advance(2);
        var rows = t.overdue();
        check(rows.stream().map(TaskService.Overdue::task).toList().equals(List.of(one,two,three)));
        check(rows.get(0).listName().equals("W") && rows.get(1).listName().equals("x".repeat(40)));
        check(t.edit(one.id(),new Change("late",null,null)).due().equals(one.due()));
        t.status(one.id(),true);
        check(t.overdue().size() == 2);
        pass("12 Overdue");

        var previous = l.all();
        var before = t.all(work);
        a.logout();
        a.login("b",PASS);
        check(l.all().isEmpty() && t.overdue().isEmpty());
        check(l.create("W").id() != work);
        for (long id : List.of(work,999L)) {
            rejects(() -> l.delete(id), MISSING);
            rejects(() -> t.add(id,"","?","bad"), MISSING);
            rejects(() -> t.all(id), MISSING);
        }
        for (long id : List.of(three.id(),999L)) {
            rejects(() -> t.get(id), MISSING);
            rejects(() -> t.edit(id,new Change("",null,null)), MISSING);
            rejects(() -> t.status(id,true), MISSING);
            rejects(() -> t.delete(id,true), MISSING);
        }
        a.logout();
        a.login("a",PASS);
        check(previous.equals(l.all()) && before.equals(t.all(work)));
        pass("Ownership");

        String script = String.join("\n","not-a-number","1","u",PASS,"2","u",PASS,"5",
                "4","درس","8","1","7","1","کار","2","","9","1","تمرین","","-",
                "10","1","1","6","1","11","1","n","8","1","11","1","بله",
                "6","1","12","3","5","0","");
        var in = new BufferedReader(new StringReader(script));
        var buffer = new StringWriter();
        new Cli(Bootstrap.create(clock),in,new PrintWriter(buffer,true),in::readLine).run();
        String output = buffer.toString();
        for (String s : List.of("عدد معتبر","هنوز فهرستی ندارید","این فهرست خالی است",
                "#1 | کار | متوسط | بدون مهلت | انجام‌نشده","تمرین | متوسط | بدون مهلت | انجام‌شده",
                "فهرست خالی نیست","حذف لغو شد","کار حذف شد","فهرست حذف شد",
                "کار عقب‌افتاده‌ای ندارید","ابتدا وارد حساب شوید")) check(output.contains(s));
        check(!output.contains(PASS));
        pass("CLI");
        System.out.println("TOTAL PASS: " + checks);
        new RepositoryChecks().run();
    }
}

package todo.cli;

import java.io.*;
import todo.model.*;
import todo.service.*;
import todo.error.DataAccessException;

public final class Cli {
    @FunctionalInterface
    public interface Secret { String read() throws IOException; }

    private final AuthService auth;
    private final ListService lists;
    private final TaskService tasks;
    private final BufferedReader in;
    private final PrintWriter out;
    private final Secret secret;
    private static final String PRIORITY = "اولویت (۱ کم، ۲ متوسط، ۳ زیاد)";

    public Cli(Services services, BufferedReader in, PrintWriter out, Secret secret) {
        this.auth = services.auth();
        this.lists = services.lists();
        this.tasks = services.tasks();
        this.in = in;
        this.out = out;
        this.secret = secret;
    }

    public void run() throws IOException {
        out.println("مدیریت کارهای روزانه | داده‌ها با بستن برنامه پاک می‌شوند.");
        while (true) {
            out.println(auth.signedIn()
                    ? "\n۳ خروج از حساب | ۴ ساخت فهرست | ۵ فهرست‌ها | ۶ حذف فهرست\n"
                    + "۷ افزودن کار | ۸ کارهای فهرست | ۹ ویرایش | ۱۰ تغییر وضعیت\n"
                    + "۱۱ حذف کار | ۱۲ عقب‌افتاده‌ها | ۰ پایان"
                    : "\n۱ ثبت‌نام | ۲ ورود | ۰ پایان");
            try {
                int choice = Integer.parseInt(read("انتخاب").strip());
                if (choice == 0) return;
                if (choice >= 3 && choice <= 12) auth.requireUser();
                execute(choice);
            } catch (EOFException end) {
                return;
            } catch (NumberFormatException ex) {
                out.println("عدد معتبر وارد کنید.");
            } catch (DataAccessException failure) {
                out.println("خطا در دسترسی به داده‌ها. دوباره تلاش کنید.");
            } catch (Rule ex) {
                out.println(ex.getMessage());
            }
        }
    }

    private void execute(int choice) throws IOException {
        switch (choice) {
            case 1, 2 -> {
                if (auth.signedIn()) throw new Rule("ابتدا از حساب خارج شوید.");
                String name = read("نام کاربری");
                out.print("رمز عبور > ");
                out.flush();
                String raw = secret.read();
                if (raw == null) throw new EOFException();
                if (choice == 1) {
                    auth.register(name, raw);
                    out.println("حساب ساخته شد. وارد شوید.");
                } else {
                    auth.login(name, raw);
                    out.println("وارد شدید.");
                }
            }
            case 3 -> {
                auth.logout();
                out.println("از حساب خارج شدید.");
            }
            case 4 -> out.println("شناسهٔ فهرست جدید = " + lists.create(read("نام فهرست")).id());
            case 5 -> {
                var rows = lists.all();
                if (rows.isEmpty()) out.println("هنوز فهرستی ندارید.");
                for (var row : rows)
                    out.printf(java.util.Locale.ROOT, "#%d | %s | باقی‌مانده = %d%n", row.id(), row.name(), row.remaining());
            }
            case 6 -> {
                lists.delete(id("فهرست"));
                out.println("فهرست حذف شد.");
            }
            case 7 -> {
                long list = id("فهرست");
                tasks.all(list); // Reject an inaccessible list before asking for details.
                show(tasks.add(list, read("عنوان"), read(PRIORITY),
                        read("مهلت میلادی YYYY-MM-DD یا خالی")));
            }
            case 8 -> {
                var rows = tasks.all(id("فهرست"));
                if (rows.isEmpty()) out.println("این فهرست خالی است.");
                rows.forEach(this::show);
            }
            case 9 -> {
                long id = id("کار");
                Task current = tasks.get(id);
                show(current);
                if (current.done()) throw new Rule("کار انجام‌شده قابل ویرایش نیست.");
                out.println("Enter برای حفظ مقدار فعلی. برای حذف مهلت، - بزنید.");
                String title = optional(read("عنوان"));
                String priority = optional(read(PRIORITY));
                String due = optional(Rule.trim(read("مهلت میلادی YYYY-MM-DD")));
                show(tasks.edit(id, new Change(title, priority, "-".equals(due) ? "" : due)));
            }
            case 10 -> {
                long id = id("کار");
                show(tasks.get(id));
                boolean target = switch (read("۱ انجام‌شده | ۲ انجام‌نشده").strip()) {
                    case "1", "۱" -> true;
                    case "2", "۲" -> false;
                    default -> throw new Rule("وضعیت نامعتبر است.");
                };
                show(tasks.status(id, target));
            }
            case 11 -> {
                long id = id("کار");
                show(tasks.get(id));
                String answer = read("کار حذف شود؟ (بله یا y برای تأیید)").strip();
                boolean yes = "بله".equals(answer) || "y".equalsIgnoreCase(answer);
                out.println(tasks.delete(id, yes) ? "کار حذف شد." : "حذف لغو شد.");
            }
            case 12 -> {
                var rows = tasks.overdue();
                if (rows.isEmpty()) out.println("کار عقب‌افتاده‌ای ندارید.");
                for (var row : rows) {
                    out.print(row.listName() + " | ");
                    show(row.task());
                }
            }
            default -> out.println("گزینه نامعتبر است.");
        }
    }

    private void show(Task task) {
        out.printf(java.util.Locale.ROOT, "#%d | %s | %s | %s | %s%n", task.id(), task.title().value(),
                task.priority().label, task.due().map(Object::toString).orElse("بدون مهلت"),
                task.done() ? "انجام‌شده" : "انجام‌نشده");
    }

    private static String optional(String text) { return text.isEmpty() ? null : text; }

    private long id(String entity) throws IOException {
        try { return Long.parseLong(read("شناسهٔ " + entity).strip()); }
        catch (NumberFormatException ex) { throw Rule.missing(); }
    }

    private String read(String prompt) throws IOException {
        out.print(prompt + " > ");
        out.flush();
        String value = in.readLine();
        if (value == null) throw new EOFException();
        return value;
    }
}

package todo.service;

import java.util.*;
import todo.model.*;

final class Memory {
    final Map<String, User> users = new LinkedHashMap<>();
    final Map<Long, TaskList> lists = new LinkedHashMap<>();
    final Map<Long, Task> tasks = new LinkedHashMap<>();
    long nextUser = 1, nextList = 1, nextTask = 1;
}

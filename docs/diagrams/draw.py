"""Generate editable, self-contained SVG diagrams. Run with Python 3.9+."""
from pathlib import Path
from html import escape
ROOT = Path(__file__).parent
ink,blue,teal,red = '#182e49','#285ba3','#096e67','#a13938'
def start(w,h):
    global body
    body=[f'<svg xmlns="http://www.w3.org/2000/svg" width="{w}" height="{h}" viewBox="0 0 {w} {h}"><defs>']
    for k,path,fill in [('arr','M0 0 L10 5 L0 10 Z',ink),('tri','M0 0 L10 5 L0 10 Z','white'),('dia','M0 5 L5 1 L10 5 L5 9 Z',ink),('open','M0 0 L10 5 L0 10','none')]:
        body.append(f'<marker id="{k}" markerWidth="12" markerHeight="12" refX="10" refY="5" orient="auto"><path d="{path}" fill="{fill}" stroke="{ink}"/></marker>')
    body.append('</defs>')
def save(name):
    (ROOT/(name+'.svg')).write_text('\n'.join(body+['</svg>']),encoding='utf-8')
def box(x,y,w,h,fill='#f5f8fc',color=blue,r=6):
    body.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" fill="{fill}" stroke="{color}" stroke-width="1.7" rx="{r}"/>')
def txt(x,y,s,n=18,c=ink,b=False,a='middle'):
    body.append(f'<text x="{x}" y="{y}" fill="{c}" text-anchor="{a}" font-family="DejaVu Sans, sans-serif" font-size="{n}" font-weight="{700 if b else 400}">{escape(s)}</text>')
def line(points,end='arr',dash=False,c=ink):
    pts=' '.join(f'{x},{y}' for x,y in points)
    marker=f' marker-end="url(#{end})"' if end else ''
    body.append(f'<polyline points="{pts}" fill="none" stroke="{c}" stroke-width="1.65" stroke-dasharray="{"6 5" if dash else "none"}"{marker}/>')
def circle(x,y,r,fill='white'):
    body.append(f'<circle cx="{x}" cy="{y}" r="{r}" fill="{fill}" stroke="{ink}" stroke-width="2"/>')
def node(x,y,w,s,c=blue):
    box(x,y,w,54,'#f3f7fd' if c==blue else '#f7faf9',c)
    txt(x+w/2,y+34,s,18,c,True)
def role(x,y,s):
    circle(x,y+5,9)
    line([(x,y+14),(x,y+35),(x-14,y+50)],None)
    line([(x,y+35),(x+14,y+50)],None)
    line([(x-19,y+23),(x+19,y+23)],None)
    txt(x,y+73,s,17,ink,True)
stories=[
('Register','Credentials','checks & hashes','New account','Duplicate / invalid','rejects','No account added'),
('Sign in','Credentials','verifies','Active session','Wrong credentials','keeps','Guest session'),
('Sign out','Logout request','clears identity','Guest session','Guest action 4–12','requires','Fresh login'),
('Create list','List name','trims & checks','Personal list','Blank / long / reused','rejects','No new list'),
('Show lists','List query','counts open','IDs, names, counts','No lists yet','returns','Empty-list notice'),
('Delete list','List ID','checks empty','Removal receipt','Any task remains','retains','List and tasks'),
('Add task','List + task details','validates','Open task with ID','Invalid field / date','rejects','No new task'),
('Show tasks','List ID','looks up','Tasks with details','Empty list','returns','No-tasks notice'),
('Edit task','Task ID + changes','checks all','Updated open task','Done / bad field','preserves','Original task'),
('Change status','Task ID + state','transitions','Task in new state','Same status','rejects','Unchanged task'),
('Delete task','Confirmed task ID','removes task','Removal receipt','User cancels','retains','Original task'),
('Find overdue','Overdue query','filters & sorts','Tasks + list names','No matches','returns','Empty-result notice')]
for group in range(4):
    start(1150,945)
    for j in range(3):
        i=group*3+j
        title,request,verb,result,bad,alt,unchanged=stories[i]
        y=315*j
        txt(12,y+25,f'{i+1:02}   {title}',23,ink,True,'start')
        for k,(req,action,out) in enumerate([(request,verb,result),(bad,alt,unchanged)]):
            t=y+75+k*135
            c=teal if not k else red
            txt(320,t-9,'MAIN' if not k else 'ALTERNATIVE',15,c,True)
            actor='Guest' if i<2 or (i==2 and k) else 'User'
            role(56,t,actor)
            node(209,t,221,req,c)
            node(555,t,124,'ToDo',blue)
            node(856,t,285,out,c)
            for x,x2,label in [(88,209,'1  submits' if not k else '1  encounters'),(430,555,'2  reaches'),(679,856,'3  '+action)]:
                line([(x,t+27),(x2,t+27)])
                txt((x+x2)/2,t+16,label,16)
            line([(998,t+54),(998,t+88),(56,t+88),(56,t+78)],'open',True)
            txt(610,t+81,'4  shows outcome to '+actor.lower(),16,c)
        line([(5,y+307),(1145,y+307)],None,False,'#bdc9d9')
    save('stories-'+str(group+1))
def cls(x,y,w,name,fields,methods,kind='entity',size=17):
    h=78+25*(len(fields)+len(methods))
    box(x,y,w,h,'white',ink,0)
    box(x,y,w,54,'#eaf2fe' if kind=='entity' else '#e4f5f2',ink,0)
    txt(x+w/2,y+20,'«'+kind+'»',15,teal)
    txt(x+w/2,y+43,name,20,ink,True)
    p=y+78
    for f in fields:
        txt(x+13,p,('+ '+f.split(' (')[0]) if '(public)' in f else (f if f=='LOW, MEDIUM, HIGH' else '− '+f),size,ink,False,'start')
        p+=25
    line([(x,p-13),(x+w,p-13)],None)
    for m in methods:
        txt(x+13,p+8,m if m.startswith(('~ ','− ','  ')) else '+ '+m,size,blue,False,'start')
        p+=25
    return y+h
start(1190,1030)
cls(10,12,510,'User',['id: long','username: String','password: PasswordHash'],['matches(raw: String): boolean'])
cls(665,12,515,'PasswordHash',['salt: String','digest: String'],['{static} create(raw: String): PasswordHash','matches(raw: String): boolean'],'value')
cls(10,290,510,'TaskList',['id: long','ownerId: long','name: ListName'],['belongsTo(userId: long): boolean'])
cls(665,290,515,'ListName',['value: String'],['ListName(value: String)'],'value')
cls(10,570,510,'Task',['id: long','listId: long','title: Title','priority: Priority','due: Optional<LocalDate>','done: boolean'],['{static} open(id: long, listId: long,','  title: String, priority: String, due: String,','  today: LocalDate): Task','edit(change: Change, today: LocalDate): Task','changeStatus(target: boolean): Task','overdue(today: LocalDate): boolean'])
cls(665,495,515,'Title',['value: String'],['Title(value: String)'],'value')
cls(665,663,515,'Priority',['LOW, MEDIUM, HIGH', 'label: String (public)'],['{static} parse(input: String): Priority'],'enumeration')
cls(665,875,515,'LocalDate',[],[],'java.time')
for a,b in [(190,290),(468,570)]:
    line([(262,a),(262,b)],None)
    txt(282,a+24,'1')
    txt(293,b-12,'0..*')
    txt(335,(a+b)/2+5,'owns' if a==190 else 'contains')
for y,card in [(95,'1'),(352,'1'),(615,'1'),(727,'1'),(925,'0..1')]:
    line([(520,y),(665,y)],'open')
    txt(634,y-9,card)
save('domain')

# UML class diagram in two views, sharing the domain types above.
start(1230,1100)
cls(10,10,365,'Main',[],['{static} main(args: String[]): void'],'entry point',15)
cls(435,10,360,'Bootstrap',[],['{static} create(clock: Clock): Services'],'factory',15)
cls(855,10,365,'Services',['auth: AuthService','lists: ListService','tasks: TaskService'],[],'record')
line([(375,58),(435,58)],'open',True)
line([(795,58),(855,58)],'open',True)
cls(10,205,365,'Cli',['auth: AuthService','lists: ListService','tasks: TaskService','in: BufferedReader','out: PrintWriter','secret: Secret'],['run(): void throws IOException'],'boundary',16)
line([(190,113),(190,205)],'open',True)
txt(246,164,'creates',16)
cls(442,225,346,'Session',[],['requireUser(): long'],'interface')
cls(855,225,365,'AuthService',['users: UserRepository','current: User [0..1]'],['register(name: String, raw: String): void','login(name: String, raw: String): void','logout(): void','signedIn(): boolean','requireUser(): long'],'service',15)
line([(855,272),(788,272)],'tri',True)
line([(375,386),(855,386)],'open')
txt(740,374,'auth',16)
cls(10,598,572,'ListService',['session: Session','lists: ListRepository','tasks: TaskReader'],['create(input: String): TaskList','all(): List<Summary>','delete(id: long): void','~ requireOwned(id: long): TaskList','~ owned(): List<TaskList>'],'service')
cls(656,598,564,'TaskService',['session: Session','lists: ListService','tasks: TaskRepository','clock: Clock'],['add(listId: long, title: String,','  priority: String, due: String): Task','all(listId: long): List<Task>','get(id: long): Task','edit(id: long, change: Change): Task','status(id: long, done: boolean): Task','delete(id: long, confirmed: boolean): boolean','overdue(): List<Overdue>'],'service')
line([(171,458),(171,598)],'open')
line([(350,458),(350,550),(1010,550),(1010,598)],'open')
line([(656,715),(582,715)],'open')
line([(478,598),(478,487),(590,487),(590,328)],'open')
line([(745,598),(745,485),(649,485),(649,328)],'open')
cls(10,915,572,'Change',['title: String [0..1]','priority: String [0..1]','due: String [0..1]'],[],'record')
save('classes-services')
start(1230,968)
cls(10,15,577,'UserRepository',[],['nextId(): long','findByName(username: String): Optional<User>','insert(user: User): void'],'interface')
cls(650,15,570,'MemoryUsers',['users: Map<String, User>','next: long'],[],'implementation')
cls(10,228,577,'ListRepository',[],['nextId(): long','find(id: long): Optional<TaskList>','byOwner(ownerId: long): List<TaskList>','insert(list: TaskList): void','delete(id: long): void'],'interface')
cls(650,228,570,'MemoryLists',['lists: Map<Long, TaskList>','next: long'],[],'implementation')
cls(10,495,577,'TaskReader',[],['byList(listId: long): List<Task>'],'interface')
cls(10,704,577,'TaskRepository',[],['nextId(): long','find(id: long): Optional<Task>','insert(task: Task): void','update(task: Task): void','delete(id: long): void'],'interface')
cls(650,704,570,'MemoryTasks',['tasks: Map<Long, Task>','next: long'],[],'implementation')
for y in [75,290,770]:
    line([(650,y),(587,y)],'tri',True)
line([(298,704),(298,598)],'tri')
txt(375,660,'extends',17)
cls(650,495,570,'todo.error.DataAccessException',[],['DataAccessException(detail: String)','DataAccessException(detail: String, cause: Throwable)'],'RuntimeException',16)
txt(615,950,'Implementations provide all operations declared by their interfaces.',18,teal,True)
save('classes-repositories')

def obj(x,y,w,name,fields):
    box(x,y,w,65+len(fields)*29,'white',ink,0)
    txt(x+w/2,y+30,name,20,blue,True)
    length=len(name)*5.85
    line([(x+w/2-length,y+35),(x+w/2+length,y+35)],None,False,blue)
    line([(x,y+46),(x+w,y+46)],None)
    for i,f in enumerate(fields): txt(x+19,y+75+i*29,f,18,ink,False,'start')
start(1160,695)
obj(10,14,450,'u : User',['id = 1','username = "sara"','password = hash'])
obj(695,14,450,'hash : PasswordHash',['salt = [redacted]','digest = [redacted]'])
line([(460,85),(695,85)],None)
obj(10,250,450,'work : TaskList',['id = 1','ownerId = 1','name = ListName("Work")'])
line([(232,166),(232,250)],None)
obj(695,213,450,'first : Task',['id = 1','listId = 1','title = Title("Review")','priority = HIGH','due = Optional.of(2028-02-28)','done = false'])
obj(695,450,450,'second : Task',['id = 2','listId = 1','title = Title("Send")','priority = LOW','due = Optional.empty()','done = true'])
line([(460,294),(695,294)],None)
line([(460,353),(572,353),(572,568),(695,568)],None)
obj(10,504,450,'row : ListService.Summary',['id = 1','name = "Work"','remaining = 1'])
line([(232,504),(232,402)],'open',True)
txt(308,459,'«derived»',16)
save('objects')

start(1190,930)
def component(x,y,w,title,info):
    box(x,y,w,122,'#f3f7fd',ink,0)
    box(x+w-39,y+12,23,29,'white',ink,0)
    for i in [17,29]: box(x+w-45,y+i,13,6,'white',ink,0)
    txt(x+w/2,y+31,'«component»',16,teal)
    txt(x+w/2,y+65,title,22,ink,True)
    txt(x+w/2,y+(87 if title=='Repository contracts' else 98),info,17)
component(10,20,448,'Launch','Main or RtlConsole • Bootstrap')
component(732,20,448,'Presentation','Cli • Cli.Secret • Swing (optional)')
component(732,267,448,'Application','AuthService • ListService • TaskService')
component(10,267,448,'Domain','User • TaskList • Task • value objects')
component(732,532,448,'Repository contracts','UserRepository • ListRepository')
txt(956,647,'TaskReader • TaskRepository',16)
component(732,787,448,'In-memory adapters','MemoryUsers • MemoryLists • MemoryTasks')
line([(458,80),(732,80)],'open',True)
txt(595,64,'creates',17)
line([(956,142),(956,267)],'open',True)
txt(1027,210,'calls',17)
line([(458,127),(543,127),(543,284),(732,284)],'open',True)
txt(630,263,'wires',17)
line([(732,342),(458,342)],'open',True)
txt(595,329,'uses',17)
line([(956,389),(956,532)],'open',True)
txt(1047,467,'depends on',17)
line([(742,787),(742,654)],'tri',True)
txt(854,739,'implements',17)
line([(732,586),(237,586),(237,389)],'open',True)
txt(475,568,'uses domain types',17)
line([(70,142),(70,193),(3,193),(3,846),(732,846)],'open',True)
txt(379,827,'constructs and injects',17)
line([(823,142),(823,185),(335,185),(335,267)],'open',True)
txt(435,171,'reads domain values',16)
line([(799,787),(799,760),(123,760),(123,389)],'open',True)
txt(418,747,'stores domain objects',17)
save('components')
start(1170,645)
def cube(x,y,w,h,title,fill):
    box(x,y,w,h,fill,ink,0)
    line([(x,y),(x+18,y-16),(x+w+18,y-16),(x+w+18,y+h-16),(x+w,y+h)],None)
    line([(x+w,y),(x+w+18,y-16)],None)
    txt(x+w/2,y+37,title,20,ink,True)
cube(14,32,1115,587,'«device»  Local computer • Windows / Linux / macOS','#f4f8fc')
cube(377,130,688,426,'«executionEnvironment»  JVM 17+','white')
box(60,253,218,156,'white',blue,0)
txt(169,296,'«user input»',18)
txt(169,340,'CLI / RTL',21,blue,True)
txt(169,375,'keyboard / display',17)
box(430,218,574,142,'#eef6fc',blue,0)
txt(717,254,'«artifact»  build/classes',20,blue,True)
txt(717,294,'Main or RtlConsole • Bootstrap • Cli',20)
txt(717,330,'services • domain • repositories',18)
line([(278,323),(430,323)],None)
txt(353,307,'local I/O',17)
box(430,428,574,95,'#edf8f5',teal,0)
txt(717,462,'«memory»  JVM heap',20,teal,True)
txt(717,496,'Three LinkedHashMap instances • session',18)
line([(717,360),(717,428)],'open',True)
txt(827,400,'reads / writes',17)
save('deployment')

start(1180,1060)
def action(x,y,w,s,c=blue):
    box(x-w/2,y-26,w,52,'#f3f7fd' if c==blue else '#fff7f4',c,22)
    txt(x,y+7,s,18,c,True)
def decision(x,y,s):
    line([(x,y-49),(x+150,y),(x,y+49),(x-150,y),(x,y-49)],None)
    txt(x,y+6,s,18,ink,True)
def guard(y,s):
    txt(398,y,s,17,teal,True)
def stop(x,y):
    circle(x,y,16)
    circle(x,y,9,ink)
circle(326,22,12,ink)
action(326,93,430,'Choose task deletion (11)')
line([(326,34),(326,67)])
for y,label,err in [(207,'Signed in?','Request login'),(457,'Exists and owned?','Show “مورد یافت نشد”'),(715,'Confirmed?','Keep task • cancel')]:
    decision(326,y,label)
    line([(476,y),(715,y)])
    txt(592,y-12,'[no]',17,red,True)
    action(890,y,350,err,red)
    line([(890,y+26),(890,y+74)])
    stop(890,y+90)
line([(326,119),(326,158)])
line([(326,256),(326,303)])
guard(285,'[yes]')
action(326,329,540,'Read ID and resolve task and parent list')
line([(326,355),(326,408)])
line([(326,506),(326,559)])
guard(538,'[yes]')
action(326,585,540,'Display task and ask for confirmation')
line([(326,611),(326,666)])
line([(326,764),(326,821)])
guard(795,'[yes]')
action(326,847,550,'Recheck ownership and delete task')
line([(326,873),(326,915)])
action(326,941,450,'Display removal receipt')
line([(326,967),(326,1010)])
stop(326,1026)
save('activity')

start(1340,996)
xs=[85,304,540,794,1060,1255]
for x,w,name in zip(xs,[135,222,195,220,174,104],[':Cli',':TaskService',':Session',':TaskRepository',':ListService',':Task']):
    box(x-w/2,18,w,56,'#eaf2fe',blue,0)
    txt(x,53,name,18,ink,True)
    line([(x,74),(x,968)],None,True)
def msg(i,j,y,s,reply=False):
    a,b=xs[i],xs[j]
    line([(a,y),(b,y)],'open' if reply else 'arr',reply)
    box((a+b)/2-len(s)*5.8,y-27,len(s)*11.6,22,'white','none',0)
    txt((a+b)/2,y-10,s,17,teal if reply else ink,True)
msg(0,1,132,'edit(id, change)')
msg(1,2,195,'requireUser()')
msg(2,1,250,'userId',True)
msg(1,3,308,'find(id)')
msg(3,1,362,'Optional.of(task)',True)
msg(1,4,420,'requireOwned(task.listId())')
msg(4,1,475,'owned list',True)
msg(1,5,538,'edit(change, today)')
box(22,568,1295,381,'none',ink,0)
box(22,568,75,38,'#e4f5f2',ink,0)
txt(59,594,'alt',18,ink,True)
box(120,574,405,27,'white','none')
txt(250,595,'[invalid field]',17,red,True)
msg(5,1,651,'Rule • unchanged task',True)
msg(1,0,696,'Rule',True)
line([(22,715),(1317,715)],None,True)
box(37,723,196,26,'white','none')
txt(145,744,'[valid change]',17,teal,True)
msg(5,1,782,'new Task',True)
msg(1,3,834,'update(updated)')
msg(3,1,884,'return (void)',True)
msg(1,0,930,'updated task',True)
save('sequence')

# Complementary view of boundary types, projections and shared errors.
start(1220,915)
cls(10,15,526,'ListService.Summary',['id: long','name: String','remaining: long'],[],'record')
cls(685,15,525,'TaskService.Overdue',['listName: String','task: Task'],[],'record')
cls(10,247,526,'Cli.Secret',[],['read(): String throws IOException'],'interface')
cls(685,247,525,'Cli',[],['Cli(services: Services, in: BufferedReader,','  out: PrintWriter, secret: Secret)','run(): void throws IOException'],'boundary')
line([(685,318),(536,318)],'open')
txt(610,302,'uses',16)
cls(10,485,526,'RtlConsole',['window: JFrame','history: JTextArea','entry: JPasswordField','send: JButton','answers: BlockingQueue<String>','pending: StringWriter','mask: char'],['{static} main(args: String[]): void','− submit(): void','− read(secret: boolean): String throws IOException','− run(): void'],'adapter',16)
line([(536,541),(944,541),(944,400)],'open',True)
txt(739,525,'creates and runs',17)
cls(685,606,525,'Rule',[],['Rule(message: String)','{static} missing(): Rule','{static} trim(input: String): String','~ {static} bounded(input: String, max: int,','  field: String): String'],'RuntimeException')
save('support')

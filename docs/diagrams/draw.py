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
            txt(1135,t-41,'MAIN' if not k else 'ALTERNATIVE',16,c,True,'end')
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
        txt(x+13,p,'− '+f,size,ink,False,'start')
        p+=25
    line([(x,p-13),(x+w,p-13)],None)
    for m in methods:
        txt(x+13,p+8,'+ '+m,size,blue,False,'start')
        p+=25
    return y+h
start(1190,920)
cls(10,12,510,'User',['id: long','username: String','password: PasswordHash'],['matches(raw: String): boolean'])
cls(665,12,515,'PasswordHash',['salt: String','digest: String'],['create(raw: String): PasswordHash','matches(raw: String): boolean'],'value')
cls(10,290,510,'TaskList',['id: long','ownerId: long','name: ListName'],['belongsTo(userId: long): boolean'])
cls(665,290,515,'ListName',['value: String'],['ListName(value: String)'],'value')
cls(10,570,510,'Task',['id: long','listId: long','title: Title','priority: Priority','due: Optional<LocalDate>','done: boolean'],['edit(change: Change, today: LocalDate): Task','changeStatus(target: boolean): Task','overdue(today: LocalDate): boolean'])
cls(665,495,515,'Title',['value: String'],['Title(value: String)'],'value')
cls(665,663,515,'Priority',['LOW, MEDIUM, HIGH'],[],'enumeration')
cls(665,808,515,'LocalDate',['ISO Gregorian date'],[],'value')
for a,b in [(165,290),(443,570)]:
    line([(262,a),(262,b)],None)
    txt(282,a+24,'1')
    txt(293,b-12,'0..*')
    txt(335,(a+b)/2+5,'owns' if a==165 else 'contains')
for y,card in [(95,'1'),(352,'1'),(615,'1'),(727,'1'),(857,'0..1')]:
    line([(520,y),(665,y)],'open')
    txt(634,y-9,card)
save('domain')

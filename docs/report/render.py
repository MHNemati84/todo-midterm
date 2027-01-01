from ctypes import *
from pathlib import Path
import xml.etree.ElementTree as ET
P,D,I,S=c_void_p,c_double,c_int,c_char_p
def bind(lib,name,result,*args):
 f=getattr(CDLL('lib'+lib),name)
 f.argtypes=args
 f.restype=result
 return f
def ca(n,res,*args): return bind('cairo.so.2','cairo_'+n,res,*args)
def rs(n,res,*args): return bind('rsvg-2.so.2','rsvg_handle_'+n,res,*args)
def svg(cr,name,x,y,w,maxh=2000):
 p=Path('docs/diagrams/'+name+'.svg')
 root=ET.parse(p).getroot()
 a,b=[float(root.get(k)) for k in ('width','height')]
 factor=min(w/a,maxh/b)
 ca('save',None,P)(cr)
 ca('translate',None,P,D,D)(cr,x+(w-a*factor)/2,y)
 ca('scale',None,P,D,D)(cr,factor,factor)
 r=rs('new_from_file',P,S,P)(str(p).encode(),None)
 assert rs('render_cairo',I,P,P)(r,cr)
 ca('restore',None,P)(cr)
 return b*factor
def create(name,w,h):
 s=ca('pdf_surface_create',P,S,D,D)(name.encode(),w,h)
 return s,ca('create',P,P)(s)
def finish(s,cr):
 ca('destroy',None,P)(cr)
 ca('surface_finish',None,P)(s)
 ca('surface_destroy',None,P)(s)
if __name__=='__main__':
 for p in Path("docs/diagrams").glob("*.svg"):
    a,b=[float(ET.parse(p).getroot().get(k)) for k in ('width','height')]
    s,cr=create('/tmp/'+p.stem+'.pdf',a,b)
    svg(cr,p.stem,0,0,a)
    finish(s,cr)

import cairocffi as cairo, os
G=[(0x1f,0x4a,0x37),(0x2a,0x7a,0x55),(0x3f,0xbf,0x7f)]
def rgb(c): return tuple(x/255 for x in c)
def rr(c,x,y,w,h,r):
    c.new_sub_path(); c.arc(x+w-r,y+r,r,-1.5708,0); c.arc(x+w-r,y+h-r,r,0,1.5708); c.arc(x+r,y+h-r,r,1.5708,3.1416); c.arc(x+r,y+r,r,3.1416,4.7124); c.close_path()
def bg(c):
    g=cairo.LinearGradient(0,0,108,108); g.add_color_stop_rgb(0,*rgb((0x16,0x2a,0x22))); g.add_color_stop_rgb(1,*rgb((0x0b,0x10,0x0e)))
    c.set_source(g); c.rectangle(0,0,108,108); c.fill()
def bone(c,x1,y1,x2,y2):
    import math
    c.set_source_rgb(*rgb((0xd5,0xdb,0xe2))); c.set_line_width(6); c.set_line_cap(cairo.LINE_CAP_ROUND)
    c.move_to(x1,y1); c.line_to(x2,y2); c.stroke()
    dx,dy=x2-x1,y2-y1; L=math.hypot(dx,dy); px,py=-dy/L*3.2,dx/L*3.2
    for x,y in ((x1,y1),(x2,y2)):
        for sgn in (1,-1):
            c.arc(x+sgn*px,y+sgn*py,4,0,6.2832); c.fill()
def fg(c):
    bone(c,37,47,71,81); bone(c,71,47,37,81)
    W=(0xf2,0xf4,0xf6); D=(0x10,0x14,0x18)
    c.set_source_rgb(*rgb(W)); c.arc(54,55,17,0,6.2832); c.fill(); rr(c,44.5,60,19,14,5); c.fill()
    c.set_source_rgb(*rgb(D))
    c.arc(46.5,57.5,4,0,6.2832); c.fill()
    c.move_to(54,61); c.line_to(51.6,65.5); c.line_to(56.4,65.5); c.close_path(); c.fill()
    c.set_line_width(1.6)
    for x in (49.5,54,58.5): c.move_to(x,68); c.line_to(x,74); c.stroke()
    c.set_line_width(2.4); c.move_to(37,50); c.line_to(72,63); c.stroke()
    c.save(); c.translate(61.5,57); c.scale(1,.9); c.arc(0,0,7.2,0,6.2832); c.restore(); c.fill()
    # tricorn hat
    c.move_to(25,47); c.curve_to(33,36,43,21,54,21); c.curve_to(65,21,75,36,83,47)
    c.curve_to(73,41,63,41,54,45); c.curve_to(45,41,35,41,25,47); c.close_path()
    c.set_source_rgb(*rgb((0x2b,0x32,0x3a))); c.fill_preserve(); c.set_source_rgb(*rgb((0x4a,0x55,0x61))); c.set_line_width(1); c.stroke()
    c.set_source_rgb(*rgb((0xe5,0xb0,0x45))); c.set_line_width(2); c.set_line_cap(cairo.LINE_CAP_ROUND)
    c.move_to(25,47); c.curve_to(35,41,45,41,54,45); c.curve_to(63,41,73,41,83,47); c.stroke()
def render(path,px,layer=None,legacy=False):
    s=cairo.ImageSurface(cairo.FORMAT_ARGB32,px,px); c=cairo.Context(s)
    if legacy:
        k=px/72; c.scale(k,k); c.translate(-18,-18); rr(c,18,18,72,72,16); c.clip(); bg(c); fg(c)
    else:
        c.scale(px/108,px/108); layer(c)
    s.write_to_png(path)
for d,m in dict(mdpi=1,hdpi=1.5,xhdpi=2,xxhdpi=3,xxxhdpi=4).items():
    os.makedirs(f'res/mipmap-{d}',exist_ok=True)
    render(f'res/mipmap-{d}/ic_launcher.png',int(48*m),legacy=True)
    render(f'res/mipmap-{d}/ic_bg.png',int(108*m),bg)
    render(f'res/mipmap-{d}/ic_fg.png',int(108*m),fg)
render('icon-preview.png',512,legacy=True)

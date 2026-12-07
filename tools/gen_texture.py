from PIL import Image
img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
px = img.load()

SKIN=(244,200,160,255); SKIN_D=(226,180,140,255)
HAIR=(110,70,40,255); HAIR_D=(90,55,30,255)
SHIRT=(70,140,210,255); SHIRT_D=(55,115,180,255)
PANTS=(60,60,120,255); SHOE=(70,50,40,255)
EYE=(30,40,80,255); WHITE=(255,255,255,255); MOUTH=(200,100,100,255); CHEEK=(240,160,150,255)

def faces(u, v, w, h, d):
    return {
        "top":    (u+d,       v,   w, d),
        "bottom": (u+d+w,     v,   w, d),
        "right":  (u,         v+d, d, h),
        "front":  (u+d,       v+d, w, h),
        "left":   (u+d+w,     v+d, d, h),
        "back":   (u+2*d+w,   v+d, w, h),
    }

def fill(rect, color):
    x, y, w, h = rect
    for i in range(w):
        for j in range(h):
            px[x+i, y+j] = color

def box(u, v, w, h, d, color):
    for r in faces(u, v, w, h, d).values():
        fill(r, color)

def put(rect, dx, dy, color):
    x, y, w, h = rect
    px[x+dx, y+dy] = color

# ---- head (0,0) 6x6x6 ----
box(0, 0, 6, 6, 6, SKIN)
f = faces(0, 0, 6, 6, 6)
fill(f["bottom"], SKIN_D)
# eyes (2 wide cute eyes), mouth, cheeks on front
fr = f["front"]
for dx in (1, 4):
    put(fr, dx, 3, EYE); put(fr, dx, 2, WHITE)
put(fr, 0, 4, CHEEK); put(fr, 5, 4, CHEEK)
put(fr, 2, 5, MOUTH); put(fr, 3, 5, MOUTH)
# face bangs painted on base too (so hair is visible even without overlay)
for dx in range(6):
    put(fr, dx, 0, HAIR)
for dx in (0, 1, 4, 5):
    put(fr, dx, 1, HAIR)
fill(f["top"], HAIR)
fill((f["back"][0], f["back"][1], 6, 4), HAIR)
fill((f["right"][0], f["right"][1], 6, 2), HAIR)
fill((f["left"][0], f["left"][1], 6, 2), HAIR)

# ---- hat / hair overlay (24,0) ----
hf = faces(24, 0, 6, 6, 6)
fill(hf["top"], HAIR)
fill((hf["back"][0], hf["back"][1], 6, 5), HAIR_D)
fill((hf["right"][0], hf["right"][1], 6, 3), HAIR)
fill((hf["left"][0], hf["left"][1], 6, 3), HAIR)
fill((hf["front"][0], hf["front"][1], 6, 1), HAIR)

# ---- body (0,12) 5x6x3 ----
box(0, 12, 5, 6, 3, SHIRT)
bf = faces(0, 12, 5, 6, 3)
fill(bf["bottom"], SHIRT_D)
for dx in range(5):
    put(bf["front"], dx, 5, PANTS)  # belt line
    put(bf["back"], dx, 5, PANTS)

# ---- arms (2x6x2) ----
for (u, v) in ((0, 24), (8, 24)):
    box(u, v, 2, 6, 2, SKIN)
    af = faces(u, v, 2, 6, 2)
    for key in ("right", "front", "left", "back"):
        x, y, w, h = af[key]
        fill((x, y, w, 3), SHIRT)
    fill(af["top"], SHIRT)
    fill(af["bottom"], SKIN_D)

# ---- legs (2x5x2) ----
for (u, v) in ((0, 34), (8, 34)):
    box(u, v, 2, 5, 2, PANTS)
    lf = faces(u, v, 2, 5, 2)
    for key in ("right", "front", "left", "back"):
        x, y, w, h = lf[key]
        fill((x, y+h-1, w, 1), SHOE)
    fill(lf["bottom"], SHOE)

img.save("src/main/resources/assets/pregnancymod/textures/entity/child.png")
print("ok", img.size)

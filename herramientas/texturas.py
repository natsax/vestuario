"""Genera los fondos de los outfits (texturas propias, sin derechos de terceros).

Uso: python3 herramientas/texturas.py app/src/main/res/drawable-nodpi
Requiere numpy, scipy y Pillow.
"""
import sys
import numpy as np
from PIL import Image
from scipy import ndimage
from scipy.spatial import cKDTree

W, H = 720, 900
rng = np.random.default_rng(20261220)


def ruido(escala, octavas=5, persistencia=0.5):
    """Ruido fractal suave (suma de ruido blanco suavizado a varias escalas), 0..1."""
    total = np.zeros((H, W))
    amp, norm = 1.0, 0.0
    s = escala
    for _ in range(octavas):
        gh, gw = max(2, int(H / s)), max(2, int(W / s))
        base = rng.random((gh, gw))
        capa = ndimage.zoom(base, (H / gh, W / gw), order=3)[:H, :W]
        total += amp * capa
        norm += amp
        amp *= persistencia
        s /= 2
    t = total / norm
    return (t - t.min()) / (t.max() - t.min() + 1e-9)


def guardar(arr, nombre, carpeta):
    img = Image.fromarray(np.clip(arr, 0, 255).astype(np.uint8), "RGB")
    img.save(f"{carpeta}/{nombre}.webp", "WEBP", quality=82, method=6)


def color(rgb, brillo):
    return np.stack([brillo * c for c in rgb], axis=-1)


def arrugado(pliegues=420):
    """Altura de papel arrugado: muchos dobleces rectos y locales que se suman sin cortes."""
    yy, xx = np.mgrid[0:H, 0:W].astype(np.float32)
    altura = np.zeros((H, W), np.float32)
    for _ in range(pliegues):
        cx, cy = rng.random() * W, rng.random() * H
        ang = rng.random() * np.pi
        r = rng.random() ** 2 * 260 + 40
        a = (rng.random() * 0.5 + 0.2) * (r / 300)
        nx, ny = np.cos(ang), np.sin(ang)
        x0, x1 = int(max(0, cx - 2.5 * r)), int(min(W, cx + 2.5 * r))
        y0, y1 = int(max(0, cy - 2.5 * r)), int(min(H, cy + 2.5 * r))
        if x0 >= x1 or y0 >= y1:
            continue
        px, py = xx[y0:y1, x0:x1] - cx, yy[y0:y1, x0:x1] - cy
        ventana = np.exp(-(px ** 2 + py ** 2) / (r * r))
        altura[y0:y1, x0:x1] += a * ventana * np.abs(nx * px + ny * py) * rng.choice([-1, 1])
    altura = ndimage.gaussian_filter(altura, 0.8)
    gy, gx = np.gradient(altura)
    luz = np.array([-0.55, -0.7, 0.45])
    norma = np.sqrt(gx ** 2 + gy ** 2 + 1)
    sombra = (gx * luz[0] + gy * luz[1] + luz[2]) / norma
    lo, hi = np.percentile(sombra, [1, 99])
    return np.clip((sombra - lo) / (hi - lo), 0, 1)


def papel_arrugado(rgb, contraste, brillo_base, carpeta, nombre, brillo_extra=0.0):
    s = arrugado()
    grano = ruido(3, 2)
    b = brillo_base + (s - 0.5) * contraste + (grano - 0.5) * 0.04
    if brillo_extra:
        b += np.clip(s - 0.8, 0, 1) * brillo_extra  # destellos en los pliegues
    guardar(color(rgb, b), nombre, carpeta)


def main(carpeta):
    # Papel arrugado negro, beige y blanco
    papel_arrugado((48, 48, 50), 1.0, 0.95, carpeta, "fondo_papel_negro", brillo_extra=1.6)
    papel_arrugado((234, 218, 196), 0.30, 0.93, carpeta, "fondo_papel_beige")
    papel_arrugado((246, 246, 244), 0.22, 0.95, carpeta, "fondo_papel_blanco")

    # Papel beige texturizado (grano fino)
    g = ruido(2, 2) * 0.6 + ruido(40, 3) * 0.4
    guardar(color((240, 228, 210), 0.93 + (g - 0.5) * 0.08), "fondo_papel_texturizado", carpeta)

    # Concreto gris
    c = ruido(120, 6, 0.55) * 0.5 + ruido(3, 2) * 0.5
    motas = (rng.random((H, W)) > 0.985) * rng.random((H, W)) * 0.25
    guardar(color((150, 150, 150), 0.95 + (c - 0.5) * 0.35 - motas), "fondo_concreto", carpeta)

    # Metal rayado gris azulado
    m = ruido(260, 6, 0.6)
    yy, xx = np.mgrid[0:H, 0:W]
    grad = 0.9 + 0.15 * (xx / W) - 0.1 * (yy / H)
    b = grad + (m - 0.5) * 0.35
    rayas = np.zeros((H, W))
    for _ in range(45):
        x0, y0 = rng.random() * W, rng.random() * H
        ang = rng.normal(-0.5, 0.25)
        largo = rng.random() * 380 + 60
        t = np.linspace(0, largo, int(largo * 2))
        xs = (x0 + np.cos(ang) * t).astype(int)
        ys = (y0 + np.sin(ang) * t).astype(int)
        ok = (xs >= 0) & (xs < W) & (ys >= 0) & (ys < H)
        rayas[ys[ok], xs[ok]] += rng.random() * 0.5 + 0.2
    rayas = ndimage.gaussian_filter(rayas, 0.6)
    manchas = ndimage.gaussian_filter((rng.random((H, W)) > 0.99996).astype(float), 5) * 60
    b = b - rayas * 0.35 - np.clip(ruido(60, 4) - 0.72, 0, 1) * 0.9
    guardar(color((188, 198, 206), b), "fondo_metal", carpeta)

    # Mármol blanco con nubes grises
    n = ruido(220, 7, 0.55)
    vetas = np.clip((n - 0.55) * 3.0, 0, 1) ** 1.5
    fino = ruido(4, 2)
    b = 0.98 - vetas * 0.25 - (fino - 0.5) * 0.03
    guardar(color((244, 244, 243), b), "fondo_marmol_blanco", carpeta)

    # Seda blanca: pliegues suaves y ondulados
    yy, xx = np.mgrid[0:H, 0:W].astype(np.float64)
    desv = ruido(300, 3) * 260
    h = np.zeros((H, W))
    for _ in range(5):
        ang = rng.random() * 0.8 + 0.4
        f = rng.random() * 0.006 + 0.004
        fase = rng.random() * 6.28
        h += np.sin((np.cos(ang) * xx + np.sin(ang) * yy + desv) * f + fase) * (rng.random() * 0.6 + 0.4)
    gy, gx = np.gradient(ndimage.gaussian_filter(h, 2) * 40)
    sombra = (-gx * 0.5 - gy * 0.7 + 0.6) / np.sqrt(gx ** 2 + gy ** 2 + 1)
    sombra = (sombra - sombra.min()) / (sombra.max() - sombra.min())
    b = 0.74 + sombra * 0.27
    guardar(color((246, 246, 248), b), "fondo_seda", carpeta)


if __name__ == "__main__":
    main(sys.argv[1] if len(sys.argv) > 1 else ".")

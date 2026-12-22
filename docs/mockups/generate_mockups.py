#!/usr/bin/env python3
"""Genera los 23 mockups SVG de referencia de Bues App (cliente y profesional).

Uso: python generate_mockups.py
Identidad: Material Design 3, fondo #F8FAFC, azul #0066FF, tarjetas blancas
redondeadas, mismos componentes en estados equivalentes de ambos flujos.
"""
from html import escape
from pathlib import Path

W, H = 390, 844
BLUE = "#0066FF"
BG = "#F8FAFC"
DARK = "#0F172A"
GRAY = "#64748B"
BORDER = "#E2E8F0"
ICE = "#E0E7FF"
WHITE = "#FFFFFF"
GREEN = "#10B981"
RED = "#DC2626"
AMBER = "#F59E0B"
PURPLE = "#7C3AED"
DARK_AMBER = "#D97706"
FONT = "-apple-system, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif"


class Canvas:
    def __init__(self):
        self.parts = []

    def add(self, s):
        self.parts.append(s)

    def rect(self, x, y, w, h, r=12, fill=WHITE, stroke=None, sw=1, opacity=None):
        st = f' stroke="{stroke}" stroke-width="{sw}"' if stroke else ""
        op = f' fill-opacity="{opacity}"' if opacity is not None else ""
        self.add(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="{r}" fill="{fill}"{st}{op}/>')

    def circle(self, cx, cy, r, fill, stroke=None, sw=1):
        st = f' stroke="{stroke}" stroke-width="{sw}"' if stroke else ""
        self.add(f'<circle cx="{cx}" cy="{cy}" r="{r}" fill="{fill}"{st}/>')

    def line(self, x1, y1, x2, y2, stroke=BORDER, sw=1):
        self.add(f'<line x1="{x1}" y1="{y1}" x2="{x2}" y2="{y2}" stroke="{stroke}" stroke-width="{sw}"/>')

    def text(self, x, y, s, size=14, weight=400, fill=DARK, anchor="start", italic=False):
        style = ' font-style="italic"' if italic else ""
        self.add(
            f'<text x="{x}" y="{y}" font-size="{size}" font-weight="{weight}" '
            f'fill="{fill}" text-anchor="{anchor}"{style}>{escape(str(s))}</text>'
        )

    def svg(self):
        body = "\n  ".join(self.parts)
        return (
            f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" '
            f'viewBox="0 0 {W} {H}" font-family="{FONT}">\n  '
            f'<rect width="{W}" height="{H}" fill="{BG}"/>\n  {body}\n</svg>\n'
        )


def status_bar(c):
    c.text(20, 24, "9:41", 12, 700, DARK)
    for i, h in enumerate((4, 6, 8, 10)):
        c.rect(300 + i * 5, 26 - h, 3, h, 1, DARK)
    c.circle(330, 21, 6, "none", DARK, 1.4)
    c.rect(342, 15, 22, 11, 3, "none", DARK, 1.4)
    c.rect(345, 18, 14, 5, 1, DARK)
    c.rect(365, 18, 2, 5, 1, DARK)


def header(c, title, subtitle=None):
    c.add(f'<path d="M26 44 l-7 7 l7 7" fill="none" stroke="{DARK}" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>')
    c.text(44, 56, title, 20, 700, DARK)
    if subtitle:
        c.text(44, 74, subtitle, 12, 400, GRAY)
        return 92
    return 78


def pill(c, x, y, label, bg, fg=WHITE, size=11, pad=9):
    w = max(44, int(len(label) * size * 0.58) + pad * 2)
    c.rect(x, y, w, 22, 11, bg)
    c.text(x + w / 2, y + 15, label, size, 700, fg, "middle")
    return w


def button(c, y, label, fill=BLUE, fg=WHITE, x=16, w=358, h=44, outlined=False, fs=14, stroke=None):
    stroke_color = stroke or fill
    if outlined:
        c.rect(x, y, w, h, 12, WHITE, stroke_color, 1.5)
        c.text(x + w / 2, y + h / 2 + 5, label, fs, 700, stroke_color, "middle")
    else:
        c.rect(x, y, w, h, 12, fill)
        c.text(x + w / 2, y + h / 2 + 5, label, fs, 700, fg, "middle")
    return y + h


def avatar(c, cx, cy, r, initials, border=True, online=False):
    if border:
        c.circle(cx, cy, r, ICE, BLUE, 3)
    else:
        c.circle(cx, cy, r, ICE)
    c.text(cx, cy + r * 0.26, initials, r * 0.62, 700, BLUE, "middle")
    if online:
        c.circle(cx + r * 0.72, cy + r * 0.72, 7, "#22C55E", WHITE, 2)


def person_card(c, y, name1, name2, rating="4.8", reviews=12, location="Envigado, Antioquia",
                age=None, badge=None, button_label=None, online=False, chevron=False,
                x=16, w=358, initials=None):
    initials = initials or (name1[:1] + name2[:1]).upper()
    top = y + 12
    if badge:
        top += 30
    cursor = top + 62  # fin de la línea de calificación
    if location:
        cursor += 18
    if age:
        cursor += 20
    height = (top - y) + (cursor - top) + 12
    if button_label:
        height += 1 + 10 + 34 + 12
    c.rect(x, y, w, height, 16, WHITE, BORDER, 1)
    if badge:
        pw = max(76, len(badge) * 7 + 28)
        c.rect(x + 12, y + 12, pw, 22, 10, "#D1FAE5")
        c.text(x + 26, y + 27, "✓", 12, 700, GREEN)
        c.text(x + 40, y + 26, badge, 11, 700, GREEN)
    avatar(c, x + 12 + 28, top + 28, 28, initials, online=online)
    tx = x + 12 + 56 + 12
    c.text(tx, top + 17, name1, 17, 700, DARK)
    c.text(tx, top + 37, name2, 17, 700, DARK)
    if chevron:
        c.text(x + w - 18, top + 37, "›", 24, 700, GRAY, "end")
    c.text(tx, top + 58, "★", 14, 700, AMBER)
    c.text(tx + 16, top + 58, rating, 13, 700, DARK)
    c.text(tx + 16 + len(rating) * 8 + 4, top + 58,
           f"· {reviews} reseñas" if reviews else "· Sin reseñas", 12, 400, GRAY)
    cy = top + 62
    if location:
        c.circle(tx + 6, cy + 8, 3, BLUE)
        c.text(tx + 16, cy + 12, location, 12, 400, GRAY)
        cy += 18
    if age:
        c.circle(tx + 6, cy + 8, 5, "none", GRAY, 1.4)
        c.line(tx + 6, cy + 5, tx + 6, cy + 8, GRAY, 1.2)
        c.line(tx + 6, cy + 8, tx + 8, cy + 9, GRAY, 1.2)
        c.text(tx + 16, cy + 12, age, 12, 400, GRAY)
        cy += 20
    if button_label:
        c.line(x + 12, cy + 10, x + w - 12, cy + 10)
        button(c, cy + 20, button_label, x=x + 16, w=w - 32, h=34, fs=13)
    return y + height


def job_card(c, y, title, desc, budget, address, status_text, status_bg,
             presence=None, x=16, w=358, compact=False, icon=None):
    h = 14 + 22 + (20 if presence else 0) + 34 + (18 if budget else 0) + (18 if address else 0) + 28 + 12
    if compact:
        h -= 18
    c.rect(x, y, w, h, 16, WHITE, BORDER, 1)
    c.text(x + 14, y + 28, title, 17, 700, DARK)
    cy = y + 40
    if presence:
        c.circle(x + 20, cy + 6, 4, "#22C55E")
        c.text(x + 30, cy + 10, presence, 11, 400, GRAY)
        cy += 20
    c.text(x + 14, cy + 12, desc, 12, 400, GRAY)
    cy += 26
    if budget:
        c.text(x + 14, cy + 12, budget, 12, 400, GRAY)
        cy += 18
    if address:
        c.text(x + 14, cy + 12, address, 12, 400, GRAY)
        cy += 18
    pill(c, x + 14, cy + 4, status_text, status_bg)
    return y + h


def photos_section(c, y, title="Fotos de la solicitud"):
    c.text(16, y + 18, title, 15, 700, DARK)
    py = y + 28
    for i in range(2):
        px = 16 + i * 183
        c.rect(px, py, 175, 96, 12, "#E2E8F0")
        c.add(f'<path d="M{px+20} {py+78} l35 -34 l25 22 l18 -16 l40 28 z" fill="#CBD5E1"/>')
        c.circle(px + 135, py + 28, 9, "#CBD5E1")
        c.text(px + 87, py + 112, f"Foto {i+1}", 10, 400, GRAY, "middle")
    return py + 122


def empty_applicants(c, y):
    c.text(16, y + 18, "Profesionales postulados (0)", 15, 700, DARK)
    c.text(W / 2, y + 62, "Aún no hay profesionales postulados", 15, 700, DARK, "middle")
    c.text(W / 2, y + 82, "Cuando alguien se postule para este trabajo,", 11, 400, GRAY, "middle")
    c.text(W / 2, y + 96, "verás su información aquí.", 11, 400, GRAY, "middle")
    return y + 112


def section_title(c, y, text):
    c.text(16, y + 18, text, 15, 700, DARK)
    return y + 28


def code_card(c, y, digits="482913", caption="Compártelo con el profesional cuando llegue.", highlight=False):
    c.rect(16, y, 358, 108, 16, ICE if highlight else WHITE, BLUE if highlight else BORDER, 1.5 if highlight else 1)
    c.text(30, y + 24, "Código de verificación", 12, 700, BLUE)
    bw = 42
    start = 30
    for i, d in enumerate(digits):
        bx = start + i * (bw + 8)
        c.rect(bx, y + 34, bw, 44, 10, WHITE, BORDER, 1)
        c.text(bx + bw / 2, y + 63, d, 22, 700, DARK, "middle")
    c.text(30, y + 96, caption, 11, 400, GRAY)
    return y + 108


def chat_bar(c, label="Chat con Andrés Ramírez", preview="Toca para abrir la conversación", initials="AR"):
    y = H - 74
    c.rect(12, y, 366, 56, 18, BLUE)
    c.circle(42, y + 28, 18, "#FFFFFF", None)
    c.circle(42, y + 28, 18, WHITE, None)
    c.circle(42, y + 28, 17, "#FFFFFF", None)
    c.text(42, y + 33, initials, 11, 700, BLUE, "middle")
    c.text(70, y + 24, label, 13, 700, WHITE)
    c.text(70, y + 40, preview, 10, 400, "#E5EDFF")
    c.circle(350, y + 28, 16, WHITE)
    c.text(350, y + 33, "↑", 16, 700, BLUE, "middle")


def sheet(c, top, title, subtitle, stars, comment, button_label, title_y_offset=0):
    c.rect(0, 0, W, H, 0, "#0F172A", None, 1, 0.35)
    c.add(f'<path d="M0 {top+20} Q0 {top} 20 {top} H370 Q390 {top} 390 {top+20} V{H} H0 Z" fill="{WHITE}"/>')
    c.rect(W / 2 - 21, top + 8, 42, 4, 2, BORDER)
    c.text(20, top + 42 + title_y_offset, title, 18, 700, DARK)
    c.text(20, top + 62 + title_y_offset, subtitle, 12, 400, GRAY)
    sy = top + 96 + title_y_offset
    for i in range(5):
        c.text(20 + i * 34, sy, "★", 30, 700, AMBER if i < stars else BORDER)
    c.rect(20, sy + 20, 350, 108, 12, BG, BORDER, 1)
    c.text(32, sy + 44, comment, 13, 400, DARK)
    button(c, sy + 144, button_label)


def dialog(c, y, h, title, lines, primary_label, secondary_label, primary_fill=BLUE):
    c.rect(0, 0, W, H, 0, "#0F172A", None, 1, 0.4)
    c.rect(24, y, 342, h, 20, WHITE)
    c.text(W / 2, y + 38, title, 18, 700, DARK, "middle")
    ty = y + 64
    for ln in lines:
        c.text(W / 2, ty, ln, 12, 400, GRAY, "middle")
        ty += 18
    button(c, y + h - 108, primary_label, fill=primary_fill, x=40, w=310, h=42)
    button(c, y + h - 56, secondary_label, outlined=True, x=40, w=310, h=42, stroke=GRAY, fs=13)


def save(name, canvas):
    path = Path(__file__).parent / name
    path.write_text(canvas.svg(), encoding="utf-8")
    print("wrote", path.name)


def chat_top(c, name, subtitle="En línea", initials="AR"):
    c.add(f'<path d="M26 44 l-7 7 l7 7" fill="none" stroke="{DARK}" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>')
    c.circle(64, 54, 18, ICE, BLUE, 2)
    c.text(64, 59, initials, 12, 700, BLUE, "middle")
    c.text(90, 50, name, 16, 700, DARK)
    c.text(90, 66, subtitle, 11, 400, GRAY)
    c.line(0, 84, W, 84, BORDER, 1)
    return 98


def bubble(c, y, lines, mine=False):
    fs = 12
    w = max(len(l) for l in lines) * fs * 0.55 + 26
    w = min(w, 300)
    h = 16 + len(lines) * 17
    x = W - 16 - w if mine else 16
    if mine:
        c.rect(x, y, w, h, 14, BLUE)
        fg = WHITE
    else:
        c.rect(x, y, w, h, 14, WHITE, BORDER, 1)
        fg = DARK
    for i, line in enumerate(lines):
        c.text(x + 12, y + 22 + i * 17, line, fs, 400, fg)
    return y + h + 8


def system_note(c, y, lines):
    for line in lines:
        c.text(W / 2, y + 12, line, 11, 400, GRAY, "middle")
        y += 16
    return y + 6


def chat_input(c, placeholder="Escribe un mensaje..."):
    y = H - 68
    c.rect(12, y, 316, 46, 23, WHITE, BORDER, 1)
    c.text(28, y + 28, placeholder, 12, 400, GRAY)
    c.circle(352, y + 23, 20, BLUE)
    c.text(352, y + 28, "↑", 16, 700, WHITE, "middle")


# ---------------------------------------------------------------- CLIENTE 01-03
def client_indirect(name, applicants, photos=True):
    c = Canvas()
    status_bar(c)
    y = header(c, "Detalle de la solicitud")
    y = job_card(
        c, y,
        title="Arreglo de fuga en la cocina",
        desc="Fuga en el tubo bajo el lavaplatos, sale agua al abrir la llave.",
        budget="Presupuesto: $150.000",
        address="Calle 24 # 15-40, Envigado",
        status_text="Abierta", status_bg="#64748B",
        presence="En línea",
    ) + 14
    if photos:
        y = photos_section(c, y) + 8
    if not applicants:
        y = empty_applicants(c, y) + 22
    else:
        y = section_title(c, y, f"Profesionales postulados ({len(applicants)})") + 4
        for (ini, n1, n2, rating, reviews, loc, age) in applicants:
            y = person_card(
                c, y, name1=n1, name2=n2, initials=ini, rating=rating, reviews=reviews,
                location=loc, age=age, badge="Postulado", button_label="Chat con el profesional"
            ) + 12
    if y + 44 <= H - 20:
        button(c, min(y + 4, H - 60), "Cancelar solicitud", outlined=True, stroke=RED)
    save(name, c)


client_indirect("01-cliente-indirecta-sin-postulaciones.svg", [])
client_indirect("02-cliente-indirecta-una-postulacion.svg",
                [("AR", "Andrés", "Ramírez", "4.8", 12, "Envigado, Antioquia", "Hace 2 horas")])
client_indirect("03-cliente-indirecta-multiples-postulaciones.svg", [
    ("AR", "Andrés", "Ramírez", "4.8", 12, "Envigado, Antioquia", "Hace 2 horas"),
    ("LG", "Laura", "Gómez", "4.6", 8, "Medellín, Antioquia", "Hace 5 horas"),
    ("CP", "Carlos", "Pérez", "5.0", 3, "Sabaneta, Antioquia", "Hace 1 día"),
], photos=False)

# 04 Chat: acuerdo de precio y contratación
c = Canvas()
status_bar(c)
y = chat_top(c, "Andrés Ramírez", "En línea", "AR")
c.rect(16, y, 358, 40, 12, "#F0F7FF", BORDER, 1)
c.text(28, y + 17, "Arreglo de fuga en la cocina", 11, 700, DARK)
c.text(28, y + 32, "Presupuesto de referencia: $150.000", 11, 400, GRAY)
y += 58
y = system_note(c, y, ["Andrés Ramírez envió su postulación.",
                       "Pueden acordar el precio y los detalles por el chat."])
y = bubble(c, y, ["Hola Laura, puedo hacerlo hoy.", "¿Te sirve en $160.000 con materiales?"])
y = bubble(c, y, ["Perfecto, ¿incluye desplazamiento?"], mine=True)
y = bubble(c, y, ["Sí, incluye desplazamiento.", "Quedo atento."])
button(c, H - 190, "Contratar profesional", fill=GREEN)
button(c, H - 136, "Rechazar profesional", outlined=True, stroke=RED)
chat_input(c)
save("04-cliente-chat-acordar-y-contratar.svg", c)

# 05 Directa enviada
for fname, status_text, status_bg, note in [
    ("05-cliente-directa-enviada.svg", "En negociación", PURPLE,
     "Solicitud enviada. Esperando que el profesional responda."),
    ("06-cliente-directa-pendiente-aceptacion.svg", "Pendiente de aceptación", DARK_AMBER,
     "El profesional aún no ha aceptado la solicitud."),
]:
    c = Canvas()
    status_bar(c)
    y = header(c, "Detalle de la solicitud")
    y = person_card(c, y, name1="Andrés", name2="Ramírez", initials="AR", rating="4.8",
                            reviews=12, location="Envigado, Antioquia", chevron=True) + 14
    y = job_card(c, y, title="Instalación de grifería",
                 desc="Cambio de grifería de cocina por una monomando nueva.",
                 budget="Presupuesto: $120.000", address="Carrera 43 # 52-10, Envigado",
                 status_text=status_text, status_bg=status_bg) + 14
    c.rect(16, y, 358, 54, 12, "#FFFBEB", "#FDE68A", 1)
    c.text(30, y + 22, "Sin código todavía", 12, 700, DARK_AMBER)
    c.text(30, y + 40, note, 11, 400, GRAY)
    y += 70
    button(c, min(y + 20, H - 150), "Cancelar solicitud", outlined=True, stroke=RED)
    chat_bar(c)
    save(fname, c)

# 07 Profesional aceptado / código disponible
for fname, highlight in [("07-cliente-profesional-aceptado.svg", False),
                         ("08-cliente-codigo-disponible.svg", True)]:
    c = Canvas()
    status_bar(c)
    y = header(c, "Detalle de la solicitud")
    y = person_card(c, y, name1="Andrés", name2="Ramírez", initials="AR", rating="4.8",
                            reviews=12, location="Envigado, Antioquia", chevron=True) + 14
    y = job_card(c, y, title="Arreglo de fuga en la cocina",
                 desc="Fuga en el tubo bajo el lavaplatos, sale agua al abrir la llave.",
                 budget="Presupuesto: $150.000", address="Calle 24 # 15-40, Envigado",
                 status_text="Aceptada", status_bg=GREEN) + 14
    y = code_card(c, y, highlight=highlight,
                  caption="Compártelo con el profesional cuando llegue." if not highlight
                  else "El profesional lo ingresará para iniciar el servicio.") + 12
    c.text(30, y + 2, "El código es de un solo uso y se invalida al iniciar.", 11, 400, GRAY)
    button(c, min(y + 18, H - 140), "Cancelar solicitud", outlined=True, stroke=RED, h=40)
    chat_bar(c)
    save(fname, c)

# 09 Servicio en curso
c = Canvas()
status_bar(c)
y = header(c, "Detalle de la solicitud")
y = person_card(c, y, name1="Andrés", name2="Ramírez", initials="AR", rating="4.8",
                        reviews=12, location="Envigado, Antioquia", chevron=True) + 14
y = job_card(c, y, title="Arreglo de fuga en la cocina",
             desc="Fuga en el tubo bajo el lavaplatos, sale agua al abrir la llave.",
             budget="Presupuesto: $150.000", address="Calle 24 # 15-40, Envigado",
             status_text="En progreso", status_bg=BLUE) + 14
c.rect(16, y, 358, 64, 12, ICE)
c.text(30, y + 24, "Servicio en curso", 13, 700, BLUE)
c.text(30, y + 44, "El profesional ya inició el trabajo.", 11, 400, GRAY)
y += 80
button(c, min(y + 10, H - 140), "Calificar profesional", fill="#94A3B8", x=16)
c.text(W / 2, min(y + 76, H - 60), "Podrás calificar cuando el servicio termine", 11, 400, GRAY, "middle")
chat_bar(c)
save("09-cliente-servicio-en-curso.svg", c)

# 10 Servicio terminado
c = Canvas()
status_bar(c)
y = header(c, "Detalle de la solicitud")
y = person_card(c, y, name1="Andrés", name2="Ramírez", initials="AR", rating="4.8",
                        reviews=12, location="Envigado, Antioquia", chevron=True) + 14
y = job_card(c, y, title="Arreglo de fuga en la cocina",
             desc="Fuga en el tubo bajo el lavaplatos, sale agua al abrir la llave.",
             budget="Presupuesto: $150.000", address="Calle 24 # 15-40, Envigado",
             status_text="Finalizado", status_bg=GREEN) + 14
c.rect(16, y, 358, 64, 12, "#ECFDF5")
c.text(30, y + 24, "Trabajo terminado", 13, 700, GREEN)
c.text(30, y + 44, "Califica al profesional para cerrar tu experiencia.", 11, 400, GRAY)
y += 80
button(c, y, "Calificar profesional", fill="#FF9800")
chat_bar(c)
save("10-cliente-servicio-terminado.svg", c)

# 11 Hoja de calificación
c = Canvas()
status_bar(c)
header(c, "Detalle de la solicitud")
sheet(c, 300, "Calificar al profesional",
      "Comparte tu experiencia con el profesional Andrés Ramírez",
      stars=4, comment="Excelente trabajo, muy puntual.", button_label="Enviar calificación")
save("11-cliente-calificar-profesional.svg", c)

# 12 Calificación enviada
c = Canvas()
status_bar(c)
header(c, "Detalle de la solicitud")
c.rect(0, 0, W, H, 0, "#0F172A", None, 1, 0.25)
c.rect(24, 220, 342, 330, 20, WHITE)
c.circle(W / 2, 286, 34, "#D1FAE5")
c.text(W / 2, 298, "✓", 32, 700, GREEN, "middle")
c.text(W / 2, 352, "¡Gracias por tu calificación!", 17, 700, DARK, "middle")
c.text(W / 2, 376, "Tu reseña fue enviada a Andrés Ramírez.", 12, 400, GRAY, "middle")
for i in range(5):
    c.text(W / 2 - 70 + i * 30, 420, "★", 26, 700, AMBER if i < 4 else BORDER)
c.text(W / 2, 448, "4.0 · Excelente trabajo, muy puntual.", 11, 400, GRAY, "middle")
button(c, 490, "Volver al inicio", x=44, w=302, h=42)
save("12-cliente-calificacion-enviada.svg", c)

# ------------------------------------------------------------- PROFESIONAL 13-23
# 13 Solicitudes disponibles
c = Canvas()
status_bar(c)
c.text(20, 58, "Hola, Andrés", 22, 700, DARK)
c.text(20, 76, "Encuentra nuevas solicitudes cerca de ti", 12, 400, GRAY)
c.circle(350, 52, 18, WHITE, BORDER)
c.text(350, 58, "🔔", 14, 400, DARK, "middle")
c.rect(16, 94, 300, 40, 12, WHITE, BORDER)
c.text(30, 119, "Buscar solicitudes...", 12, 400, GRAY)
c.circle(354, 114, 18, BLUE)
c.text(354, 119, "≡", 16, 700, WHITE, "middle")
y = 148
reqs = [
    ("Hace 15 min", "Abierta", "Arreglo de fuga en la cocina",
     "Fuga en el tubo bajo el lavaplatos, sale agua al abrir la llave.",
     "$150.000", "Calle 24 # 15-40, Envigado"),
    ("Hace 40 min", "Abierta", "Instalación de grifería",
     "Cambio de grifería de cocina por una monomando nueva.",
     "$120.000", "Carrera 43 # 52-10, Envigado"),
    ("Hace 2 horas", "Abierta", "Mantenimiento de tubería",
     "Revisión general de tuberías del baño principal.",
     "$90.000", "Calle 10 # 30-15, Medellín"),
]
for (time, st, title, desc, price, addr) in reqs:
    h = 178
    c.rect(16, y, 358, h, 16, WHITE, BORDER, 1)
    c.text(30, y + 22, time, 11, 400, GRAY)
    pill(c, 30, y + 30, st, DARK)
    pill(c, 300, y + 22, "Directa", PURPLE)
    c.text(30, y + 76, title, 16, 700, DARK)
    c.text(30, y + 94, desc, 11, 400, GRAY)
    c.text(30, y + 116, price, 13, 700, GREEN)
    c.text(30, y + 136, addr, 11, 400, GRAY)
    c.circle(348, y + 142, 18, BG, BORDER)
    c.text(348, y + 147, "→", 15, 700, GRAY, "middle")
    y += h + 12
save("13-profesional-solicitudes-disponibles.svg", c)

# 14 Detalle de solicitud (profesional)
c = Canvas()
status_bar(c)
y = header(c, "Solicitud de servicio", "Plomería")
y = person_card(c, y, name1="Laura", name2="Gómez", initials="LG", rating="4.9",
                        reviews=5, location="Rionegro, Antioquia", online=True, chevron=True) + 14
c.rect(16, y, 358, 164, 16, "#F0F7FF", BORDER, 1)
c.text(30, y + 26, "Plomería", 17, 700, DARK)
c.text(30, y + 48, "Fuga en el tubo bajo el lavaplatos, sale agua al abrir la llave.", 12, 400, GRAY)
c.text(30, y + 86, "Hace 2 horas", 11, 400, GRAY)
c.text(30, y + 114, "Calle 24 # 15-40, Envigado", 11, 400, GRAY)
c.text(30, y + 144, "$ 150.000 COP", 16, 700, DARK)
c.text(186, y + 144, "Precio ofertado por el cliente", 11, 400, GRAY)
y += 178
c.rect(16, y, 358, 78, 14, "#E9F7EF")
c.text(30, y + 24, "Solicitud disponible", 13, 700, GREEN)
c.text(30, y + 44, "Conversa con el cliente y acuerda el precio por el chat.", 11, 400, GRAY)
c.text(30, y + 60, "Tu solicitud se envía al escribir el primer mensaje.", 11, 400, GRAY)
chat_bar(c, "Chat con Laura Gómez", "Toca para abrir la conversación", initials="LG")
save("14-profesional-detalle-solicitud.svg", c)

# 15 Chat en borrador: el primer mensaje envía la postulación
c = Canvas()
status_bar(c)
y = chat_top(c, "Laura Gómez", "Cliente", "LG")
c.rect(16, y + 4, 358, 70, 12, "#E0E7FF", None, 1)
c.text(28, y + 24, "Aún no has enviado tu postulación.", 11, 700, BLUE)
c.text(28, y + 42, "Tu solicitud se envía al escribir el primer mensaje.", 11, 400, DARK)
c.text(28, y + 58, "Así solo contactas a los clientes que te interesan.", 11, 400, GRAY)
y += 92
y = system_note(c, y, ["Acuerda el precio y los detalles por el chat."])
chat_input(c, "Escribe tu primer mensaje...")
save("15-profesional-chat-borrador-postulacion.svg", c)

# 16 Postulación enviada (detalle del profesional)
c = Canvas()
status_bar(c)
y = header(c, "Solicitud de servicio", "Arreglo de fuga en la cocina")
y = person_card(c, y, name1="Laura", name2="Gómez", initials="LG", rating="4.9",
                        reviews=5, location="Rionegro, Antioquia", online=True, chevron=True) + 14
y = job_card(c, y, title="Arreglo de fuga en la cocina",
             desc="Fuga en el tubo bajo el lavaplatos, sale agua al abrir la llave.",
             budget="Presupuesto de referencia: $150.000",
             address="Calle 24 # 15-40, Envigado",
             status_text="En negociación", status_bg=PURPLE) + 14
c.rect(16, y, 358, 92, 14, "#FFFBEB", "#FDE68A", 1)
c.text(30, y + 24, "Postulación enviada", 14, 700, DARK_AMBER)
c.text(30, y + 44, "Acuerda el precio y los detalles por el chat.", 11, 400, GRAY)
c.text(30, y + 60, "El cliente elegirá al profesional y podrás iniciar", 11, 400, GRAY)
c.text(30, y + 76, "el servicio cuando te acepte.", 11, 400, GRAY)
chat_bar(c, "Chat con Laura Gómez", "Toca para abrir la conversación", initials="LG")
save("16-profesional-postulacion-enviada.svg", c)

# 17 Consulta directa recibida (chat con el cliente)
c = Canvas()
status_bar(c)
y = chat_top(c, "Laura Gómez", "Cliente", "LG")
c.rect(16, y, 358, 40, 12, "#F0F7FF", BORDER, 1)
c.text(28, y + 17, "Instalación de grifería", 11, 700, DARK)
c.text(28, y + 32, "Presupuesto de referencia: $120.000", 11, 400, GRAY)
y += 58
y = system_note(c, y, ["Laura Gómez te contactó directamente.",
                       "Pueden acordar el precio y los detalles por el chat."])
y = bubble(c, y, ["Hola Andrés, necesito instalar", "una grifería nueva en la cocina."])
y = bubble(c, y, ["Hola Laura, claro que sí.", "¿Te sirve hoy en la tarde?"], mine=True)
y = bubble(c, y, ["Perfecto, ¿en cuánto queda?"])
button(c, H - 190, "Aceptar solicitud", fill=GREEN)
button(c, H - 136, "Rechazar solicitud", outlined=True, stroke=RED)
chat_input(c)
save("17-profesional-consulta-directa-recibida.svg", c)

# 18 Diálogo para rechazar una solicitud directa
c = Canvas()
status_bar(c)
header(c, "Solicitud de servicio", "Instalación de grifería")
dialog(c, 230, 290, "Rechazar solicitud",
       ["¿Deseas rechazar esta consulta?", "La conversación se cerrará y el cliente",
        "será notificado."],
       "Rechazar", "Cancelar", primary_fill=RED)
save("18-profesional-rechazar-solicitud-dialogo.svg", c)

# 19 Servicio aceptado
c = Canvas()
status_bar(c)
y = header(c, "Solicitud de servicio", "Arreglo de fuga en la cocina")
y = person_card(c, y, name1="Laura", name2="Gómez", initials="LG", rating="4.9",
                        reviews=5, location="Rionegro, Antioquia", online=True, chevron=True) + 14
y = job_card(c, y, title="Arreglo de fuga en la cocina",
             desc="Fuga en el tubo bajo el lavaplatos, sale agua al abrir la llave.",
             budget="Presupuesto de referencia: $150.000",
             address="Calle 24 # 15-40, Envigado",
             status_text="Aceptada", status_bg=GREEN) + 14
c.rect(16, y, 358, 64, 12, ICE)
c.text(30, y + 24, "Servicio aceptado", 13, 700, BLUE)
c.text(30, y + 44, "El cliente aceptó tu oferta. Inicia el servicio cuando llegues.", 11, 400, GRAY)
y += 80
button(c, y, "Iniciar servicio")
chat_bar(c, "Chat con Laura Gómez", "Toca para abrir la conversación", initials="LG")
save("19-profesional-servicio-aceptado.svg", c)

# 20 Introducir código (hoja inferior real de la app)
c = Canvas()
status_bar(c)
header(c, "Solicitud de servicio", "Arreglo de fuga en la cocina")
dim = Canvas()
dim.parts = list(c.parts)
dim.rect(0, 0, W, H, 0, "#0F172A", None, 1, 0.35)
top = 420
dim.add(f'<path d="M0 {top+20} Q0 {top} 20 {top} H370 Q390 {top} 390 {top+20} V{H} H0 Z" fill="{WHITE}"/>')
dim.rect(W / 2 - 21, top + 8, 42, 4, 2, BORDER)
dim.text(20, top + 48, "Iniciar servicio", 20, 700, DARK)
dim.text(20, top + 76, "Ingresa el código de verificación de 6 dígitos", 13, 400, GRAY)
dim.text(20, top + 94, "que el cliente te compartió.", 13, 400, GRAY)
dim.rect(20, top + 112, 350, 56, 12, WHITE, BLUE, 1.5)
dim.text(34, top + 146, "482913", 18, 700, DARK)
button(dim, top + 188, "Iniciar", x=20, w=350)
dim.text(W / 2, top + 270, "Cancelar", 13, 400, GRAY, "middle")
save("20-profesional-introducir-codigo.svg", dim)

# 21 Servicio en curso
c = Canvas()
status_bar(c)
y = header(c, "Solicitud de servicio", "Arreglo de fuga en la cocina")
y = person_card(c, y, name1="Laura", name2="Gómez", initials="LG", rating="4.9",
                        reviews=5, location="Rionegro, Antioquia", online=True, chevron=True) + 14
y = job_card(c, y, title="Arreglo de fuga en la cocina",
             desc="Fuga en el tubo bajo el lavaplatos, sale agua al abrir la llave.",
             budget="Presupuesto de referencia: $150.000",
             address="Calle 24 # 15-40, Envigado",
             status_text="En progreso", status_bg=BLUE) + 14
c.rect(16, y, 358, 64, 12, ICE)
c.text(30, y + 24, "Servicio en progreso", 13, 700, BLUE)
c.text(30, y + 44, "Finaliza el servicio cuando termines el trabajo.", 11, 400, GRAY)
y += 80
button(c, y, "Finalizar servicio")
chat_bar(c, "Chat con Laura Gómez", "Toca para abrir la conversación", initials="LG")
save("21-profesional-servicio-en-curso.svg", c)

# 22 Finalizar servicio
c = Canvas()
status_bar(c)
header(c, "Solicitud de servicio", "Arreglo de fuga en la cocina")
dialog(c, 230, 300, "Finalizar servicio",
       ["¿Confirmas que terminaste el servicio de", "'Arreglo de fuga en la cocina'?"],
       "Finalizar servicio", "Cancelar", primary_fill=BLUE)
save("22-profesional-finalizar-servicio.svg", c)

# 23 Calificar cliente
c = Canvas()
status_bar(c)
header(c, "Solicitud de servicio", "Arreglo de fuga en la cocina")
sheet(c, 300, "Calificar al cliente",
      "Comparte tu experiencia con el cliente Laura Gómez",
      stars=5, comment="Muy amable y clara con las indicaciones.", button_label="Enviar calificación")
save("23-profesional-calificar-cliente.svg", c)

print("Listo: 23 mockups generados.")

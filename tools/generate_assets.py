"""Generate the demo SVG artwork used by the mall, admin and mini program.

Run from the repository root:
    python tools/generate_assets.py
"""
import shutil
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "frontend" / "mall" / "public" / "images"
OUT.mkdir(parents=True, exist_ok=True)
MIRRORS = [
    ROOT / "frontend" / "admin" / "public" / "images",
    ROOT / "backend" / "src" / "main" / "resources" / "static" / "images",
]

FONT = "'Microsoft YaHei','PingFang SC','Noto Sans SC',sans-serif"

PRODUCTS = [
    ("p1", "幼猫粮", "KITTEN FOOD", "🐱", "#FFE9DC", "#FFD0B8", "#E98F5D", "#FFF8F2"),
    ("p2", "无谷猫粮", "GRAIN FREE", "🐈", "#E9F4E3", "#CFE7C6", "#6E9E62", "#F8FCF6"),
    ("p3", "成猫粮", "ADULT CAT", "🐱", "#FFF1D8", "#FFDFAC", "#C99A4C", "#FFFBF2"),
    ("p4", "小型犬粮", "SMALL DOG", "🐶", "#E6F0FB", "#C9DEF5", "#5E86B5", "#F7FAFE"),
    ("p5", "冻干狗粮", "FREEZE DRIED", "🐕", "#FBE7DA", "#F5CDB4", "#C4784D", "#FFF9F5"),
    ("p6", "猫条零食", "CAT SNACK", "🍗", "#FFE7ED", "#FFC8D6", "#D9738C", "#FFF8FA"),
    ("p7", "冻干零食", "TREATS", "🦴", "#F4E9DD", "#E7D2BC", "#A9835B", "#FEFAF5"),
    ("p8", "互动玩具", "PLAY TOY", "🧶", "#E9F1FF", "#CFE0FF", "#5E7FBE", "#F8FAFF"),
    ("p9", "智能用品", "SMART PET", "💧", "#E4F4F1", "#C5E8E2", "#3D9387", "#F7FCFB"),
    ("p10", "出行用品", "TRAVEL", "🎒", "#EEEAF9", "#DAD2F1", "#7A6DA8", "#FBFAFE"),
    ("p11", "清洁护理", "GROOMING", "🧴", "#FAEDE3", "#F1D7C6", "#B98159", "#FFFBF8"),
    ("p12", "医疗保健", "HEALTH", "💊", "#E9F6EA", "#CFECD2", "#5C9863", "#F9FDFA"),
]

SERVICES = [
    ("s1", "洗护美容", "猫咪基础洗护", "🛁", "#FFE4D8", "#FFC7B0", "#E8835B"),
    ("s2", "洗护美容", "狗狗精致美容", "✂️", "#E6F1FB", "#C9DDF4", "#5E84AE"),
    ("s3", "寄养服务", "宠物寄养标准间", "🏠", "#FDF0D8", "#FBDFAC", "#C09548"),
    ("s4", "医疗体检", "宠物全面体检", "🩺", "#E7F5F1", "#C8E9E1", "#3E9387"),
    ("s5", "行为训练", "幼犬行为训练", "🎾", "#EFF4E2", "#DDE8C3", "#7E975A"),
    ("s6", "上门服务", "上门喂养服务", "🥣", "#F9E9E2", "#F2D0C0", "#C07A58"),
]


def product_svg(code, label, english, emoji, c1, c2, accent, light):
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="800" height="800" viewBox="0 0 800 800">
  <defs>
    <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0" stop-color="{c1}"/><stop offset="1" stop-color="{c2}"/>
    </linearGradient>
    <radialGradient id="glow" cx=".5" cy=".45" r=".5">
      <stop offset="0" stop-color="{light}" stop-opacity=".95"/><stop offset="1" stop-color="{light}" stop-opacity="0"/>
    </radialGradient>
    <filter id="sh" x="-30%" y="-30%" width="160%" height="160%">
      <feDropShadow dx="0" dy="16" stdDeviation="18" flood-color="{accent}" flood-opacity=".22"/>
    </filter>
  </defs>
  <rect width="800" height="800" fill="url(#bg)"/>
  <circle cx="650" cy="140" r="190" fill="{light}" opacity=".55"/>
  <circle cx="120" cy="660" r="170" fill="{light}" opacity=".45"/>
  <circle cx="400" cy="360" r="250" fill="url(#glow)"/>
  <g opacity=".28" fill="{accent}">
    <ellipse cx="96" cy="170" rx="11" ry="15" transform="rotate(-20 96 170)"/>
    <ellipse cx="73" cy="192" rx="7" ry="9" transform="rotate(-32 73 192)"/>
    <ellipse cx="119" cy="193" rx="7" ry="9" transform="rotate(14 119 193)"/>
    <ellipse cx="96" cy="214" rx="11" ry="14"/>
    <ellipse cx="690" cy="600" rx="12" ry="16" transform="rotate(18 690 600)"/>
    <ellipse cx="666" cy="622" rx="8" ry="10" transform="rotate(8 666 622)"/>
    <ellipse cx="714" cy="622" rx="8" ry="10" transform="rotate(-14 714 622)"/>
    <ellipse cx="690" cy="644" rx="12" ry="15"/>
  </g>
  <g filter="url(#sh)">
    <circle cx="400" cy="355" r="200" fill="{light}" opacity=".8"/>
    <text x="400" y="440" font-size="260" text-anchor="middle" font-family="'Segoe UI Emoji','Apple Color Emoji',sans-serif">{emoji}</text>
  </g>
  <g>
    <rect x="230" y="628" width="340" height="86" rx="43" fill="{light}" opacity=".92"/>
    <text x="400" y="672" text-anchor="middle" font-size="30" font-weight="700" fill="{accent}" font-family="{FONT}">{label}</text>
    <text x="400" y="697" text-anchor="middle" font-size="12" letter-spacing="4" fill="{accent}" opacity=".65" font-family="{FONT}">{english}</text>
  </g>
  <text x="400" y="760" text-anchor="middle" font-size="11" letter-spacing="6" fill="{accent}" opacity=".35" font-family="{FONT}">PET &amp; LOVE</text>
</svg>'''


def service_svg(code, category, name, emoji, c1, c2, accent):
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="900" height="620" viewBox="0 0 900 620">
  <defs>
    <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0" stop-color="{c1}"/><stop offset="1" stop-color="{c2}"/>
    </linearGradient>
    <filter id="sh" x="-40%" y="-40%" width="180%" height="180%">
      <feDropShadow dx="0" dy="14" stdDeviation="16" flood-color="{accent}" flood-opacity=".25"/>
    </filter>
  </defs>
  <rect width="900" height="620" fill="url(#bg)"/>
  <circle cx="740" cy="110" r="190" fill="#fff" opacity=".35"/>
  <circle cx="120" cy="540" r="150" fill="#fff" opacity=".25"/>
  <path d="M0 430c140-60 260 40 420 0s300-80 480-20v210H0z" fill="#fff" opacity=".22"/>
  <g filter="url(#sh)">
    <circle cx="470" cy="280" r="150" fill="#fff" opacity=".75"/>
    <text x="470" y="345" font-size="150" text-anchor="middle" font-family="'Segoe UI Emoji','Apple Color Emoji',sans-serif">{emoji}</text>
  </g>
  <text x="70" y="110" font-size="13" letter-spacing="4" fill="{accent}" opacity=".8" font-family="{FONT}">{category}</text>
  <text x="70" y="160" font-size="38" font-weight="800" fill="#3E342C" font-family="{FONT}">{name}</text>
  <text x="70" y="196" font-size="12" letter-spacing="3" fill="{accent}" opacity=".55" font-family="{FONT}">PET CARE SERVICE</text>
  <g transform="translate(70,500)">
    <rect width="150" height="42" rx="21" fill="#fff" opacity=".85"/>
    <text x="75" y="27" text-anchor="middle" font-size="13" font-weight="700" fill="{accent}" font-family="{FONT}">专业门店服务</text>
  </g>
</svg>'''


def store_svg(code, name, accent, c1, c2):
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="1200" height="620" viewBox="0 0 1200 620">
  <defs>
    <linearGradient id="sky" x1="0" y1="0" x2="0" y2="1">
      <stop offset="0" stop-color="{c1}"/><stop offset="1" stop-color="{c2}"/>
    </linearGradient>
  </defs>
  <rect width="1200" height="620" fill="url(#sky)"/>
  <circle cx="980" cy="120" r="70" fill="#fff" opacity=".55"/>
  <g opacity=".25" fill="#fff">
    <ellipse cx="880" cy="90" rx="110" ry="34"/><ellipse cx="960" cy="70" rx="80" ry="28"/>
    <ellipse cx="260" cy="130" rx="90" ry="26"/>
  </g>
  <rect y="460" width="1200" height="160" fill="#D9C7B2" opacity=".55"/>
  <rect x="180" y="210" width="840" height="300" rx="10" fill="#FFF9F1"/>
  <rect x="150" y="170" width="900" height="70" rx="12" fill="{accent}"/>
  <g fill="#FFF4E6" opacity=".9">
    <rect x="150" y="170" width="90" height="70" rx="10"/>
    <rect x="330" y="170" width="90" height="70" rx="10"/>
    <rect x="510" y="170" width="90" height="70" rx="10"/>
    <rect x="690" y="170" width="90" height="70" rx="10"/>
    <rect x="870" y="170" width="90" height="70" rx="10"/>
  </g>
  <rect x="250" y="300" width="210" height="210" rx="8" fill="{accent}" opacity=".16"/>
  <rect x="740" y="300" width="210" height="210" rx="8" fill="{accent}" opacity=".16"/>
  <rect x="500" y="330" width="200" height="180" rx="8" fill="{accent}" opacity=".28"/>
  <circle cx="590" cy="420" r="8" fill="{accent}" opacity=".6"/>
  <rect x="630" y="410" width="8" height="30" rx="4" fill="{accent}" opacity=".6"/>
  <g fill="{accent}" opacity=".7">
    <circle cx="300" cy="370" r="24"/><circle cx="410" cy="370" r="24"/>
    <path d="M276 470c0-36 18-58 50-58s50 22 50 58z"/>
    <path d="M760 410l60 0 20 100h-100z"/>
  </g>
  <text x="600" y="545" text-anchor="middle" font-size="28" font-weight="800" fill="#4A382B" font-family="{FONT}">{name}</text>
</svg>'''


def staff_svg(code, emoji, accent, c1, c2):
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="400" height="400" viewBox="0 0 400 400">
  <defs>
    <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0" stop-color="{c1}"/><stop offset="1" stop-color="{c2}"/>
    </linearGradient>
  </defs>
  <rect width="400" height="400" fill="url(#bg)"/>
  <circle cx="200" cy="190" r="130" fill="#fff" opacity=".55"/>
  <text x="200" y="275" font-size="150" text-anchor="middle" font-family="'Segoe UI Emoji','Apple Color Emoji',sans-serif">{emoji}</text>
  <circle cx="200" cy="200" r="198" fill="none" stroke="{accent}" stroke-opacity=".18" stroke-width="2"/>
</svg>'''


def banner_svg(index, title, sub, emoji, c1, c2, accent):
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="1600" height="620" viewBox="0 0 1600 620">
  <defs>
    <linearGradient id="bg" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0" stop-color="{c1}"/><stop offset="1" stop-color="{c2}"/>
    </linearGradient>
  </defs>
  <rect width="1600" height="620" fill="url(#bg)"/>
  <circle cx="1380" cy="120" r="260" fill="#fff" opacity=".25"/>
  <circle cx="1250" cy="520" r="180" fill="#fff" opacity=".18"/>
  <path d="M900 620c120-160 260-180 420-120s220 60 280 20v100z" fill="#fff" opacity=".2"/>
  <g opacity=".5" fill="{accent}">
    <ellipse cx="120" cy="120" rx="10" ry="13" transform="rotate(-20 120 120)"/>
    <ellipse cx="100" cy="140" rx="6" ry="8"/><ellipse cx="140" cy="140" rx="6" ry="8"/>
    <ellipse cx="120" cy="158" rx="10" ry="12"/>
  </g>
  <text x="110" y="230" font-size="64" font-weight="900" fill="#3E342C" font-family="{FONT}">{title}</text>
  <text x="112" y="290" font-size="24" fill="#5E5147" font-family="{FONT}">{sub}</text>
  <rect x="110" y="340" width="190" height="58" rx="29" fill="{accent}"/>
  <text x="205" y="377" text-anchor="middle" font-size="18" font-weight="700" fill="#fff" font-family="{FONT}">立即选购</text>
  <text x="1450" y="420" font-size="300" text-anchor="middle" font-family="'Segoe UI Emoji','Apple Color Emoji',sans-serif" opacity=".92">{emoji}</text>
</svg>'''


def category_svg(emoji, c1, c2):
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="200" height="200" viewBox="0 0 200 200">
  <defs><linearGradient id="g" x1="0" y1="0" x2="1" y2="1">
    <stop offset="0" stop-color="{c1}"/><stop offset="1" stop-color="{c2}"/>
  </linearGradient></defs>
  <rect width="200" height="200" rx="100" fill="url(#g)"/>
  <text x="100" y="132" font-size="84" text-anchor="middle" font-family="'Segoe UI Emoji','Apple Color Emoji',sans-serif">{emoji}</text>
</svg>'''


def main():
    for item in PRODUCTS:
        (OUT / "products").mkdir(exist_ok=True)
        (OUT / "products" / f"{item[0]}.svg").write_text(product_svg(*item), encoding="utf-8")

    # product detail illustration
    (OUT / "products" / "p1-detail.svg").write_text(
        product_svg("p1d", "皇家 K36 幼猫粮", "KITTEN NUTRITION", "🐱", "#FFF2E5", "#FFD9C2", "#D98A5B", "#FFFBF7"),
        encoding="utf-8",
    )

    for item in SERVICES:
        (OUT / "services").mkdir(exist_ok=True)
        (OUT / "services" / f"{item[0]}.svg").write_text(service_svg(*item), encoding="utf-8")

    stores = [
        ("store1", "宠爱之家 · 静安店", "#E8835B", "#FFE3D2", "#FFD0B8"),
        ("store2", "宠爱之家 · 浦东店", "#3D9387", "#DFF2EE", "#C4E7E1"),
    ]
    for code, name, accent, c1, c2 in stores:
        (OUT / "stores").mkdir(exist_ok=True)
        (OUT / "stores" / f"{code}.svg").write_text(store_svg(code, name, accent, c1, c2), encoding="utf-8")

    staff = [
        ("staff1", "👩‍🎨", "#E8835B", "#FFE6D9", "#FFD2BE"),
        ("staff2", "👨‍⚕️", "#3D9387", "#E3F4F0", "#C8E9E3"),
        ("staff3", "🧑‍🏫", "#7A6DA8", "#EEEAF9", "#DAD2F1"),
        ("staff4", "👩‍🔧", "#B98159", "#F7EADF", "#EED4C2"),
    ]
    for code, emoji, accent, c1, c2 in staff:
        (OUT / "staff").mkdir(exist_ok=True)
        (OUT / "staff" / f"{code}.svg").write_text(staff_svg(code, emoji, accent, c1, c2), encoding="utf-8")

    banners = [
        ("banner1", "毛孩子的冬日补给站", "主粮满 199 减 30 · 会员再享 95 折", "🐱", "#FFE7D8", "#FFC9AE", "#E8835B"),
        ("banner2", "洗护美容 新客立减", "专业门店 · 持证美容师 · 全程可视", "🛁", "#E2F3EF", "#C4E7E1", "#3D9387"),
        ("banner3", "智能用品焕新季", "让养宠更简单，精选智能好物", "💧", "#E8EFFB", "#CFE0F8", "#5E7FBE"),
    ]
    for code, title, sub, emoji, c1, c2, accent in banners:
        (OUT / "banners").mkdir(exist_ok=True)
        (OUT / "banners" / f"{code}.svg").write_text(banner_svg(code, title, sub, emoji, c1, c2, accent), encoding="utf-8")

    categories = [
        ("cat-food", "🐱", "#FFE7D6", "#FFD3B8"),
        ("dog-food", "🐶", "#E8F1FB", "#CFE0F6"),
        ("snack", "🦴", "#F7EBDD", "#EED6BE"),
        ("toy", "🧶", "#E9F0FF", "#D3E0FA"),
        ("clean", "🛁", "#E4F4F1", "#C8E9E3"),
        ("clothes", "👕", "#FFE8EE", "#FFD0DC"),
        ("health", "💊", "#EAF6EB", "#D2EDD5"),
        ("smart", "📱", "#EEEAF9", "#DAD2F1"),
        ("travel", "🎒", "#F9EADF", "#F1D5C2"),
    ]
    for code, emoji, c1, c2 in categories:
        (OUT / "categories").mkdir(exist_ok=True)
        (OUT / "categories" / f"{code}.svg").write_text(category_svg(emoji, c1, c2), encoding="utf-8")

    # favicon
    favicon = '''<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 64 64">
  <rect width="64" height="64" rx="16" fill="#FF7A59"/>
  <g fill="#FFF6EC">
    <ellipse cx="23" cy="24" rx="6" ry="8"/><ellipse cx="41" cy="24" rx="6" ry="8"/>
    <ellipse cx="13" cy="36" rx="5" ry="6.5"/><ellipse cx="51" cy="36" rx="5" ry="6.5"/>
    <path d="M32 30c-8 0-14 6.5-14 12.5C18 47.5 22 50 26.5 50c2.4 0 4-.9 5.5-2 1.5 1.1 3.1 2 5.5 2C42 50 46 47.5 46 42.5 46 36.5 40 30 32 30Z"/>
  </g>
</svg>'''
    (OUT / "favicon.svg").write_text(favicon, encoding="utf-8")

    # Mirror the generated artwork into the admin console and backend static assets
    for mirror in MIRRORS:
        mirror.mkdir(parents=True, exist_ok=True)
        for source in OUT.rglob("*.svg"):
            target = mirror / source.relative_to(OUT)
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(source, target)

    print(f"generated {len(list(OUT.rglob('*.svg')))} svg files in {OUT}")


if __name__ == "__main__":
    main()

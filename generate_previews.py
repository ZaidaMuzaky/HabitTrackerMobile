import os
from PIL import Image, ImageDraw, ImageFont

base_res = "/home/helel/porto/HabitTrackerMobile/app/src/main/res/drawable-nodpi"
os.makedirs(base_res, exist_ok=True)

def generate_single_widget_preview():
    w, h = 512, 512
    img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    # Card Background (White, 48dp corner radius)
    card_margin = 24
    corner = 56
    card_bbox = [card_margin, card_margin, w - card_margin, h - card_margin]
    
    # Shadow
    for s in range(12, 0, -2):
        s_bbox = [card_margin - s, card_margin - s, w - card_margin + s, h - card_margin + s]
        alpha = int(8 * (1 - s/12))
        draw.rounded_rectangle(s_bbox, radius=corner + s, fill=(100, 116, 139, alpha))
        
    draw.rounded_rectangle(card_bbox, radius=corner, fill=(255, 255, 255, 255))
    
    # Top Bar: Title & Cycle Button
    # Title
    draw.text((64, 60), "Morning Hydration", fill=(30, 41, 59, 255), font_size=30)
    # Cycle button
    cb_size = 48
    cb_x, cb_y = w - 64 - cb_size, 54
    draw.rounded_rectangle([cb_x, cb_y, cb_x + cb_size, cb_y + cb_size], radius=24, fill=(241, 245, 249, 255))
    draw.text((cb_x + 14, cb_y + 8), "↻", fill=(100, 116, 139, 255), font_size=26)
    
    # Streak Pill
    draw.rounded_rectangle([64, 112, 230, 148], radius=18, fill=(255, 247, 237, 255))
    draw.text((78, 118), "🔥 3 d streak", fill=(255, 138, 61, 255), font_size=19)
    
    # Center Hero: Progress Metric Card
    draw.rounded_rectangle([64, 175, w - 64, 345], radius=28, fill=(248, 250, 252, 255))
    draw.text((96, 200), "7", fill=(255, 138, 61, 255), font_size=56)
    draw.text((140, 222), "/ 8 Glasses", fill=(100, 116, 139, 255), font_size=24)
    draw.text((w - 180, 220), "88% Done", fill=(56, 178, 172, 255), font_size=20)
    
    # Progress Bar Track
    bar_y = 295
    draw.rounded_rectangle([96, bar_y, w - 96, bar_y + 16], radius=8, fill=(226, 232, 240, 255))
    # Active Progress
    draw.rounded_rectangle([96, bar_y, int(96 + (w - 192) * 0.88), bar_y + 16], radius=8, fill=(255, 138, 61, 255))
    
    # Bottom: Status Text & Action Buttons (+1 and Check)
    draw.text((64, 388), "Today's Target", fill=(148, 163, 184, 255), font_size=20)
    draw.text((64, 416), "Almost there! ✨", fill=(56, 178, 172, 255), font_size=22)
    
    # Button 1: "+1"
    b1_w, b1_h = 76, 60
    b1_x = w - 64 - b1_w - 74
    b1_y = 385
    draw.rounded_rectangle([b1_x, b1_y, b1_x + b1_w, b1_y + b1_h], radius=30, fill=(255, 138, 61, 255))
    draw.text((b1_x + 20, b1_y + 14), "+1", fill=(255, 255, 255, 255), font_size=26)
    
    # Button 2: "✓"
    b2_w, b2_h = 60, 60
    b2_x = w - 64 - b2_w
    b2_y = 385
    draw.rounded_rectangle([b2_x, b2_y, b2_x + b2_w, b2_y + b2_h], radius=30, fill=(241, 245, 249, 255))
    draw.text((b2_x + 18, b2_y + 14), "✓", fill=(56, 178, 172, 255), font_size=26)
    
    out_path = os.path.join(base_res, "single_habit_widget_preview.png")
    img.save(out_path)
    print("Generated single_habit_widget_preview.png")

def generate_daily_widget_preview():
    w, h = 1024, 512
    img = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)
    
    card_margin = 24
    corner = 56
    card_bbox = [card_margin, card_margin, w - card_margin, h - card_margin]
    
    # Shadow
    for s in range(12, 0, -2):
        s_bbox = [card_margin - s, card_margin - s, w - card_margin + s, h - card_margin + s]
        alpha = int(8 * (1 - s/12))
        draw.rounded_rectangle(s_bbox, radius=corner + s, fill=(100, 116, 139, alpha))
        
    draw.rounded_rectangle(card_bbox, radius=corner, fill=(255, 255, 255, 255))
    
    # Header: "Today's Habits" + Badge "75% Done"
    draw.text((64, 56), "Today's Habits", fill=(30, 41, 59, 255), font_size=34)
    # Badge
    draw.rounded_rectangle([w - 64 - 170, 52, w - 64, 98], radius=23, fill=(255, 138, 61, 255))
    draw.text((w - 64 - 150, 62), "75% Done", fill=(255, 255, 255, 255), font_size=22)
    
    # Habit Rows (3 items)
    row_y = 120
    rows = [
        ("Morning Hydration", "7/8 Glasses", True, "+1", True),
        ("Read 20 Pages", "20/20 Pages", False, "✓", True),
        ("Evening Meditation", "Completed", False, "✓", True),
        ("No Sugar Challenge", "Completed", False, "✓", True)
    ]
    
    for i, (title, sub, has_plus, btn_text, is_done) in enumerate(rows):
        ry = row_y + i * 86
        draw.rounded_rectangle([64, ry, w - 64, ry + 74], radius=22, fill=(248, 250, 252, 255))
        
        # Title & Sub
        draw.text((92, ry + 12), title, fill=(30, 41, 59, 255), font_size=23)
        sub_color = (56, 178, 172, 255) if is_done else (100, 116, 139, 255)
        draw.text((92, ry + 42), sub, fill=sub_color, font_size=18)
        
        # Buttons on right
        if has_plus:
            # +1 Button
            bx1 = w - 64 - 130
            draw.rounded_rectangle([bx1, ry + 13, bx1 + 54, ry + 61], radius=24, fill=(255, 138, 61, 255))
            draw.text((bx1 + 14, ry + 22), "+1", fill=(255, 255, 255, 255), font_size=20)
            
            # Check Button
            bx2 = w - 64 - 64
            draw.rounded_rectangle([bx2, ry + 13, bx2 + 48, ry + 61], radius=24, fill=(226, 232, 240, 255))
            draw.text((bx2 + 15, ry + 22), "✓", fill=(100, 116, 139, 255), font_size=20)
        else:
            bx = w - 64 - 58
            color = (56, 178, 172, 255) if is_done else (255, 138, 61, 255)
            draw.rounded_rectangle([bx, ry + 13, bx + 48, ry + 61], radius=24, fill=color)
            draw.text((bx + 15, ry + 22), btn_text, fill=(255, 255, 255, 255), font_size=20)
            
    out_path = os.path.join(base_res, "daily_habit_list_widget_preview.png")
    img.save(out_path)
    print("Generated daily_habit_list_widget_preview.png")

generate_single_widget_preview()
generate_daily_widget_preview()


from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import getSampleStyleSheet
from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer
from reportlab.lib.units import inch
import imageio.v2 as imageio
import numpy as np
import math

OUTPUT = Path("uploads/sample")
OUTPUT.mkdir(parents=True, exist_ok=True)

def font(size):
    try:
        return ImageFont.truetype("arial.ttf", size)
    except OSError:
        return ImageFont.load_default()

def create_image(filename, title, subtitle, color, fmt):
    image = Image.new("RGB", (1280, 720), "#f3f6fb")
    draw = ImageDraw.Draw(image)

    draw.rounded_rectangle(
        (65, 65, 1215, 655),
        radius=35,
        fill="white"
    )
    draw.rounded_rectangle(
        (65, 65, 1215, 260),
        radius=35,
        fill=color
    )
    draw.text((115, 115), "CMS RESOURCE LIBRARY",
              font=font(25), fill="white")
    draw.text((115, 320), title,
              font=font(54), fill="#172554")
    draw.text((115, 415), subtitle,
              font=font(29), fill="#475569")

    draw.rounded_rectangle(
        (115, 520, 440, 585),
        radius=18,
        fill=color
    )
    draw.text((145, 537), "JAVA FULL STACK",
              font=font(23), fill="white")

    draw.text((900, 590), "DEMO CONTENT",
              font=font(20), fill="#64748b")

    image.save(OUTPUT / filename, format=fmt, quality=92)
    print("Created:", filename)

# 1. JPEG tutorial image
create_image(
    "spring-boot-tutorial.jpg",
    "Spring Boot Tutorial",
    "Build modern Java web applications",
    "#2563eb",
    "JPEG"
)

# 2. PNG architecture diagram
create_image(
    "cms-architecture-diagram.png",
    "CMS Architecture",
    "Controller -> Service -> Repository",
    "#0f766e",
    "PNG"
)

# 3. PDF Java best practices guide
pdf_path = OUTPUT / "java-best-practices.pdf"
styles = getSampleStyleSheet()

story = [
    Paragraph("Java Best Practices", styles["Title"]),
    Spacer(1, 0.25 * inch),
    Paragraph(
        "A Practical Guide for Java Full Stack Developers",
        styles["Heading2"]
    ),
    Spacer(1, 0.2 * inch),
]

sections = [
    ("1. Follow Layered Architecture",
     "Separate controllers, services, repositories, and model classes. "
     "Keep business logic out of controllers."),
    ("2. Write Readable Code",
     "Use meaningful variable names, consistent formatting, and small "
     "methods that have a clear responsibility."),
    ("3. Handle Exceptions Properly",
     "Validate input, handle expected failures, and return appropriate "
     "HTTP status codes from REST endpoints."),
    ("4. Secure Your Application",
     "Use Spring Security, password hashing, role-based authorization, "
     "and safe handling of uploaded files."),
    ("5. Use Database Transactions",
     "Apply transaction boundaries to operations that must succeed or "
     "fail together."),
    ("6. Test Your Application",
     "Write unit and integration tests for important business workflows. "
     "Test both successful and failure scenarios."),
    ("7. Manage Dependencies",
     "Use Maven to manage dependencies and keep versions consistent."),
    ("8. Document Your Code",
     "Maintain a useful README with setup instructions, configuration, "
     "features, and demo credentials where appropriate.")
]

for heading, body in sections:
    story.append(Paragraph(heading, styles["Heading3"]))
    story.append(Paragraph(body, styles["BodyText"]))
    story.append(Spacer(1, 0.15 * inch))

SimpleDocTemplate(str(pdf_path), pagesize=A4).build(story)
print("Created: java-best-practices.pdf")

# 4. Short playable MP4 demonstration video
video_path = OUTPUT / "spring-boot-demo.mp4"
width, height = 1280, 720
fps = 24
duration_seconds = 6

with imageio.get_writer(
    str(video_path),
    fps=fps,
    codec="libx264",
    pixelformat="yuv420p",
    macro_block_size=16
) as writer:

    for frame_number in range(fps * duration_seconds):
        image = Image.new("RGB", (width, height), "#101827")
        draw = ImageDraw.Draw(image)

        draw.rounded_rectangle(
            (65, 55, 1215, 665),
            radius=30,
            fill="#ffffff"
        )
        draw.rounded_rectangle(
            (65, 55, 1215, 165),
            radius=30,
            fill="#14532d"
        )

        draw.text((110, 90), "SPRING BOOT CMS DEMO",
                  font=font(36), fill="white")

        draw.text((110, 220), "Content Management System",
                  font=font(42), fill="#172554")

        draw.text((110, 305), "Manage content, categories and tags",
                  font=font(27), fill="#334155")

        draw.text((110, 365), "Upload and preview media files",
                  font=font(27), fill="#334155")

        draw.text((110, 425), "Manage publishing workflows",
                  font=font(27), fill="#334155")

        progress = (frame_number / (fps * duration_seconds - 1))
        draw.rounded_rectangle(
            (110, 540, 1110, 565),
            radius=10,
            fill="#dbeafe"
        )
        draw.rounded_rectangle(
            (110, 540, 110 + int(1000 * progress), 565),
            radius=10,
            fill="#2563eb"
        )

        draw.text((110, 590), "JAVA 17  |  SPRING BOOT  |  THYMELEAF",
                  font=font(22), fill="#475569")

        writer.append_data(np.asarray(image))

print("Created: spring-boot-demo.mp4")

print("\nGenerated files:")
for file in sorted(OUTPUT.iterdir()):
    print(f"{file.name}: {file.stat().st_size:,} bytes")

print("\nAll four sample files created successfully.")

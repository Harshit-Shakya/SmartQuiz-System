import os
import shutil
import sys
import tempfile
import zipfile
import xml.etree.ElementTree as ET
from PIL import Image

W_NS = "http://schemas.openxmlformats.org/wordprocessingml/2006/main"
WP_NS = "http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing"
A_NS = "http://schemas.openxmlformats.org/drawingml/2006/main"
PIC_NS = "http://schemas.openxmlformats.org/drawingml/2006/picture"
R_NS = "http://schemas.openxmlformats.org/officeDocument/2006/relationships"
REL_NS = "http://schemas.openxmlformats.org/package/2006/relationships"
CT_NS = "http://schemas.openxmlformats.org/package/2006/content-types"

ET.register_namespace("w", W_NS)
ET.register_namespace("wp", WP_NS)
ET.register_namespace("a", A_NS)
ET.register_namespace("pic", PIC_NS)
ET.register_namespace("r", R_NS)


def w_tag(tag):
    return f"{{{W_NS}}}{tag}"


def add_text_paragraph(body, text, style=None, page_break=False, bold=False):
    p = ET.Element(w_tag("p"))
    p_pr = ET.SubElement(p, w_tag("pPr"))
    if style:
        p_style = ET.SubElement(p_pr, w_tag("pStyle"))
        p_style.set(f"{{{W_NS}}}val", style)
    if page_break:
        ET.SubElement(p_pr, w_tag("pageBreakBefore"))
    spacing = ET.SubElement(p_pr, w_tag("spacing"))
    spacing.set(f"{{{W_NS}}}after", "120")
    r = ET.SubElement(p, w_tag("r"))
    if bold:
        r_pr = ET.SubElement(r, w_tag("rPr"))
        ET.SubElement(r_pr, w_tag("b"))
    t = ET.SubElement(r, w_tag("t"))
    t.set("{http://www.w3.org/XML/1998/namespace}space", "preserve")
    t.text = text
    body.append(p)


def build_image_paragraph(rel_id, image_name, width_px, height_px, image_index):
    emu_per_px = 9525
    max_width_px = 580
    if width_px > max_width_px:
        scale = max_width_px / float(width_px)
        width_px = int(width_px * scale)
        height_px = int(height_px * scale)

    cx = width_px * emu_per_px
    cy = height_px * emu_per_px

    p = ET.Element(w_tag("p"))
    r = ET.SubElement(p, w_tag("r"))
    drawing = ET.SubElement(r, w_tag("drawing"))
    inline = ET.SubElement(drawing, f"{{{WP_NS}}}inline")
    inline.set("distT", "0")
    inline.set("distB", "0")
    inline.set("distL", "0")
    inline.set("distR", "0")

    extent = ET.SubElement(inline, f"{{{WP_NS}}}extent")
    extent.set("cx", str(cx))
    extent.set("cy", str(cy))

    effect = ET.SubElement(inline, f"{{{WP_NS}}}effectExtent")
    for key in ("l", "t", "r", "b"):
        effect.set(key, "0")

    doc_pr = ET.SubElement(inline, f"{{{WP_NS}}}docPr")
    doc_pr.set("id", str(image_index))
    doc_pr.set("name", f"Picture {image_index}")

    c_nv = ET.SubElement(inline, f"{{{WP_NS}}}cNvGraphicFramePr")
    locks = ET.SubElement(c_nv, f"{{{A_NS}}}graphicFrameLocks")
    locks.set("noChangeAspect", "1")

    graphic = ET.SubElement(inline, f"{{{A_NS}}}graphic")
    graphic_data = ET.SubElement(graphic, f"{{{A_NS}}}graphicData")
    graphic_data.set("uri", "http://schemas.openxmlformats.org/drawingml/2006/picture")

    pic = ET.SubElement(graphic_data, f"{{{PIC_NS}}}pic")
    nv_pic_pr = ET.SubElement(pic, f"{{{PIC_NS}}}nvPicPr")
    c_nv_pr = ET.SubElement(nv_pic_pr, f"{{{PIC_NS}}}cNvPr")
    c_nv_pr.set("id", "0")
    c_nv_pr.set("name", image_name)
    ET.SubElement(nv_pic_pr, f"{{{PIC_NS}}}cNvPicPr")

    blip_fill = ET.SubElement(pic, f"{{{PIC_NS}}}blipFill")
    blip = ET.SubElement(blip_fill, f"{{{A_NS}}}blip")
    blip.set(f"{{{R_NS}}}embed", rel_id)
    stretch = ET.SubElement(blip_fill, f"{{{A_NS}}}stretch")
    ET.SubElement(stretch, f"{{{A_NS}}}fillRect")

    sp_pr = ET.SubElement(pic, f"{{{PIC_NS}}}spPr")
    xfrm = ET.SubElement(sp_pr, f"{{{A_NS}}}xfrm")
    off = ET.SubElement(xfrm, f"{{{A_NS}}}off")
    off.set("x", "0")
    off.set("y", "0")
    ext = ET.SubElement(xfrm, f"{{{A_NS}}}ext")
    ext.set("cx", str(cx))
    ext.set("cy", str(cy))
    prst = ET.SubElement(sp_pr, f"{{{A_NS}}}prstGeom")
    prst.set("prst", "rect")
    ET.SubElement(prst, f"{{{A_NS}}}avLst")

    return p


def main(docx_path, images_dir):
    temp_dir = tempfile.mkdtemp(prefix="smartquiz_docx_")
    try:
        with zipfile.ZipFile(docx_path, "r") as zf:
            zf.extractall(temp_dir)

        document_xml = os.path.join(temp_dir, "word", "document.xml")
        rels_xml = os.path.join(temp_dir, "word", "_rels", "document.xml.rels")
        content_types_xml = os.path.join(temp_dir, "[Content_Types].xml")
        media_dir = os.path.join(temp_dir, "word", "media")
        os.makedirs(media_dir, exist_ok=True)

        doc_tree = ET.parse(document_xml)
        body = doc_tree.getroot().find(w_tag("body"))

        sect_pr = None
        for child in list(body):
            if child.tag == w_tag("sectPr"):
                sect_pr = child
                body.remove(child)
                break

        rels_tree = ET.parse(rels_xml)
        rels_root = rels_tree.getroot()
        existing_ids = []
        for rel in rels_root.findall(f"{{{REL_NS}}}Relationship"):
            rid = rel.get("Id", "")
            if rid.startswith("rId"):
                try:
                    existing_ids.append(int(rid[3:]))
                except ValueError:
                    pass
        next_rid_num = max(existing_ids or [0]) + 1

        add_text_paragraph(body, "PROJECT SCREENSHOTS", style="Heading1", page_break=True, bold=True)
        add_text_paragraph(body, "The following screenshots show the principal screens of the implemented Smart Quiz System.", style="")

        image_files = [
            ("login.png", "Figure 1: Login Screen"),
            ("admin.png", "Figure 2: Admin Dashboard"),
            ("student.png", "Figure 3: Student Dashboard"),
            ("questions.png", "Figure 4: Question Bank"),
            ("results.png", "Figure 5: Results Dashboard"),
        ]

        image_index = 100
        for filename, caption in image_files:
            src_path = os.path.join(images_dir, filename)
            if not os.path.exists(src_path):
                continue

            dst_name = filename
            shutil.copy2(src_path, os.path.join(media_dir, dst_name))

            rel_id = f"rId{next_rid_num}"
            next_rid_num += 1
            rel = ET.SubElement(rels_root, f"{{{REL_NS}}}Relationship")
            rel.set("Id", rel_id)
            rel.set("Type", "http://schemas.openxmlformats.org/officeDocument/2006/relationships/image")
            rel.set("Target", f"media/{dst_name}")

            with Image.open(src_path) as img:
                width_px, height_px = img.size

            add_text_paragraph(body, caption, style="Heading2")
            body.append(build_image_paragraph(rel_id, dst_name, width_px, height_px, image_index))
            image_index += 1

        if sect_pr is not None:
            body.append(sect_pr)

        doc_tree.write(document_xml, encoding="utf-8", xml_declaration=True)
        rels_tree.write(rels_xml, encoding="utf-8", xml_declaration=True)

        ct_tree = ET.parse(content_types_xml)
        ct_root = ct_tree.getroot()
        has_png = False
        for default in ct_root.findall(f"{{{CT_NS}}}Default"):
            if default.get("Extension") == "png":
                has_png = True
                break
        if not has_png:
            default = ET.SubElement(ct_root, f"{{{CT_NS}}}Default")
            default.set("Extension", "png")
            default.set("ContentType", "image/png")
            ct_tree.write(content_types_xml, encoding="utf-8", xml_declaration=True)

        out_path = docx_path
        rebuilt = docx_path + ".rebuilt"
        with zipfile.ZipFile(rebuilt, "w", zipfile.ZIP_DEFLATED) as zf:
            for root, _, files in os.walk(temp_dir):
                for file in files:
                    full_path = os.path.join(root, file)
                    arcname = os.path.relpath(full_path, temp_dir)
                    zf.write(full_path, arcname)

        os.replace(rebuilt, out_path)
    finally:
        shutil.rmtree(temp_dir, ignore_errors=True)


if __name__ == "__main__":
    if len(sys.argv) != 3:
        raise SystemExit("Usage: insert_report_screenshots.py <docx> <images_dir>")
    main(sys.argv[1], sys.argv[2])

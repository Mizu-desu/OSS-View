# -*- coding: utf-8 -*-
"""
OSS-View 实验报告 Word 文档生成器
将Markdown格式的实验报告转换为Word文档
"""

import os
import sys
import re

def check_and_install_docx():
    """检查并安装python-docx库"""
    try:
        import docx
        print("✓ python-docx 已安装")
        return True
    except ImportError:
        print("× python-docx 未安装，正在安装...")
        import subprocess
        try:
            subprocess.check_call([sys.executable, "-m", "pip", "install", "python-docx"])
            print("✓ python-docx 安装成功")
            return True
        except Exception as e:
            print(f"✗ 安装失败: {e}")
            return False

def parse_markdown_to_word(md_file, docx_file):
    """将Markdown文件转换为Word文档"""
    from docx import Document
    from docx.shared import Pt, Inches, RGBColor
    from docx.enum.text import WD_ALIGN_PARAGRAPH
    from docx.oxml.ns import qn
    
    # 创建Word文档
    doc = Document()
    
    # 设置默认字体
    doc.styles['Normal'].font.name = '微软雅黑'
    doc.styles['Normal']._element.rPr.rFonts.set(qn('w:eastAsia'), '微软雅黑')
    doc.styles['Normal'].font.size = Pt(10.5)
    
    # 读取Markdown文件
    with open(md_file, 'r', encoding='utf-8') as f:
        lines = f.readlines()
    
    print(f"📄 读取文件: {md_file}")
    print(f"📝 总行数: {len(lines)}")
    
    in_code_block = False
    in_table = False
    table_data = []
    code_lines = []
    
    for i, line in enumerate(lines):
        line = line.rstrip()
        
        # 跳过Mermaid图表
        if '```mermaid' in line:
            in_code_block = True
            continue
        
        if in_code_block:
            if line.startswith('```') and 'mermaid' not in line:
                in_code_block = False
            continue
        
        # 处理标题
        if line.startswith('#'):
            level = len(line) - len(line.lstrip('#'))
            title_text = line.lstrip('#').strip()
            
            if level == 1:
                # 一级标题
                p = doc.add_heading(title_text, level=1)
                p.alignment = WD_ALIGN_PARAGRAPH.CENTER
                for run in p.runs:
                    run.font.size = Pt(22)
                    run.font.bold = True
                    run.font.color.rgb = RGBColor(0, 64, 133)
            elif level == 2:
                # 二级标题
                p = doc.add_heading(title_text, level=2)
                for run in p.runs:
                    run.font.size = Pt(18)
                    run.font.color.rgb = RGBColor(0, 112, 192)
            elif level == 3:
                # 三级标题
                p = doc.add_heading(title_text, level=3)
                for run in p.runs:
                    run.font.size = Pt(14)
                    run.font.color.rgb = RGBColor(68, 114, 196)
            else:
                # 四级及以下标题
                p = doc.add_heading(title_text, level=4)
                for run in p.runs:
                    run.font.size = Pt(12)
            
            continue
        
        # 处理表格
        if line.startswith('|') and line.endswith('|'):
            if not in_table:
                in_table = True
                table_data = []
            
            # 跳过分隔行
            if re.match(r'^\|[\s\-:]+\|', line):
                continue
            
            # 解析表格行
            cells = [cell.strip() for cell in line.split('|')[1:-1]]
            table_data.append(cells)
            continue
        else:
            # 表格结束，创建Word表格
            if in_table and table_data:
                if len(table_data) > 0:
                    table = doc.add_table(rows=len(table_data), cols=len(table_data[0]))
                    table.style = 'Light Grid Accent 1'
                    
                    for row_idx, row_data in enumerate(table_data):
                        for col_idx, cell_data in enumerate(row_data):
                            cell = table.rows[row_idx].cells[col_idx]
                            cell.text = cell_data
                            # 设置表头样式
                            if row_idx == 0:
                                for paragraph in cell.paragraphs:
                                    for run in paragraph.runs:
                                        run.font.bold = True
                    
                    doc.add_paragraph()  # 表格后添加空行
                
                in_table = False
                table_data = []
        
        # 处理列表
        if re.match(r'^[\-\*]\s+', line):
            text = re.sub(r'^[\-\*]\s+', '', line)
            p = doc.add_paragraph(text, style='List Bullet')
            continue
        
        if re.match(r'^\d+\.\s+', line):
            text = re.sub(r'^\d+\.\s+', '', line)
            p = doc.add_paragraph(text, style='List Number')
            continue
        
        # 处理分隔线
        if line.strip() == '---':
            doc.add_paragraph()
            continue
        
        # 处理普通段落
        if line.strip():
            # 处理加粗文本
            p = doc.add_paragraph()
            
            # 简单的粗体处理
            parts = re.split(r'(\*\*[^*]+\*\*)', line)
            for part in parts:
                if part.startswith('**') and part.endswith('**'):
                    run = p.add_run(part[2:-2])
                    run.font.bold = True
                else:
                    p.add_run(part)
    
    # 保存文档
    doc.save(docx_file)
    print(f"✅ Word文档生成成功: {docx_file}")
    return True

def main():
    """主函数"""
    print("=" * 60)
    print("OSS-View 实验报告 Word 文档生成器")
    print("=" * 60)
    print()
    
    # 检查并安装依赖
    if not check_and_install_docx():
        print("\n❌ 无法安装必要的库，请手动安装: pip install python-docx")
        return False
    
    # 文件路径
    script_dir = os.path.dirname(os.path.abspath(__file__))
    md_file = os.path.join(script_dir, "oss-project-analysis-report.md")
    docx_file = os.path.join(script_dir, "OSS-View文件管理系统-实验报告.docx")
    
    # 检查输入文件
    if not os.path.exists(md_file):
        print(f"❌ 找不到Markdown文件: {md_file}")
        return False
    
    print(f"📂 输入文件: {md_file}")
    print(f"📂 输出文件: {docx_file}")
    print()
    
    # 转换
    try:
        parse_markdown_to_word(md_file, docx_file)
        print()
        print("🎉 转换完成！")
        print(f"📄 Word文档已保存到: {docx_file}")
        return True
    except Exception as e:
        print(f"\n❌ 转换失败: {e}")
        import traceback
        traceback.print_exc()
        return False

if __name__ == "__main__":
    success = main()
    sys.exit(0 if success else 1)

# -*- coding: utf-8 -*-
"""
为Markdown报告添加源代码片段
"""

import os
import re

# 项目根目录
PROJECT_ROOT = r"C:\Users\0\Desktop\OSS-View"

# 源代码片段定义
CODE_SNIPPETS = {
    "file_deduplication": {
        "title": "### 4.2.3.1 文件去重实现代码\n\n**后端实现 (FileService.java)**:",
        "file": os.path.join(PROJECT_ROOT, "backend/oss-user-service/src/main/java/cn/edu/zjut/oss/userservice/service/FileService.java"),
        "start_line": 100,
        "end_line": 139,
        "language": "java",
        "description": "文件去重机制的核心实现，通过MD5哈希值检测重复文件并复用物理存储。"
    },
    "chunk_upload_check": {
        "title": "### 4.2.2.1 分片上传检查代码\n\n**后端实现 (FileService.java)**:",
        "file": os.path.join(PROJECT_ROOT, "backend/oss-user-service/src/main/java/cn/edu/zjut/oss/userservice/service/FileService.java"),
        "start_line": 243,
        "end_line": 296,
        "language": "java",
        "description": "检查文件是否已存在(秒传)或已上传的分片(断点续传)。"
    },
    "chunk_merge": {
        "title": "### 4.2.2.2 分片合并代码\n\n**后端实现 (FileService.java)**:",
        "file": os.path.join(PROJECT_ROOT, "backend/oss-user-service/src/main/java/cn/edu/zjut/oss/userservice/service/FileService.java"),
        "start_line": 323,
        "end_line": 407,
        "language": "java",
        "description": "将所有分片按序合并为完整文件，并进行MD5校验。"
    },
    "range_download": {
        "title": "### 4.3.2.1 断点续传下载代码\n\n**后端实现 (FileController.java)**:",
        "file": os.path.join(PROJECT_ROOT, "backend/oss-user-service/src/main/java/cn/edu/zjut/oss/userservice/controller/FileController.java"),
        "start_line": 147,
        "end_line": 184,
        "language": "java",
        "description": "处理HTTP Range请求，实现断点续传下载。"
    },
    "storage_quota_check": {
        "title": "### 4.6.2.1 存储配额检查代码\n\n**后端实现 (FileService.java)**:",
        "file": os.path.join(PROJECT_ROOT, "backend/oss-user-service/src/main/java/cn/edu/zjut/oss/userservice/service/FileService.java"),
        "start_line": 472,
        "end_line": 507,
        "language": "java",
        "description": "检查用户存储配额，防止超出限制。"
    },
    "smart_delete": {
        "title": "### 4.5.1.1 智能删除实现代码\n\n**后端实现 (FileService.java)**:",
        "file": os.path.join(PROJECT_ROOT, "backend/oss-user-service/src/main/java/cn/edu/zjut/oss/userservice/service/FileService.java"),
        "start_line": 181,
        "end_line": 223,
        "language": "java",
        "description": "基于引用计数的智能删除机制，只有无引用时才删除物理文件。"
    },
    "frontend_chunk_upload": {
        "title": "### 4.2.2.3 前端分片上传代码\n\n**前端实现 (chunkUpload.js)**:",
        "file": os.path.join(PROJECT_ROOT, "frontend/src/utils/chunkUpload.js"),
        "start_line": 63,
        "end_line": 138,
        "language": "javascript",
        "description": "前端大文件分片上传实现，包含MD5计算、秒传检测、进度回调。"
    },
    "security_config": {
        "title": "### 3.4.1 Spring Security配置代码\n\n**安全配置 (SecurityConfig.java)**:",
        "file": os.path.join(PROJECT_ROOT, "backend/oss-user-service/src/main/java/cn/edu/zjut/oss/userservice/config/SecurityConfig.java"),
        "start_line": 24,
        "end_line": 42,
        "language": "java",
        "description": "Spring Security配置，实现JWT认证和CORS支持。"
    },
    "router_guard": {
        "title": "### 3.4.2 前端路由守卫代码\n\n**路由守卫 (router/index.js)**:",
        "file": os.path.join(PROJECT_ROOT, "frontend/src/router/index.js"),
        "start_line": 126,
        "end_line": 159,
        "language": "javascript",
        "description": "前端路由守卫实现，检查用户认证和权限。"
    }
}

def read_file_lines(file_path, start_line, end_line):
    """读取文件指定行"""
    try:
        with open(file_path, 'r', encoding='utf-8') as f:
            lines = f.readlines()
            return ''.join(lines[start_line-1:end_line])
    except Exception as e:
        print(f"读取文件失败 {file_path}: {e}")
        return None

def create_code_block(code, language, description):
    """创建代码块"""
    code_block = f"\n**代码说明**: {description}\n\n"
    code_block += f"```{language}\n"
    code_block += code
    if not code.endswith('\n'):
        code_block += '\n'
    code_block += "```\n\n"
    return code_block

def insert_code_snippets(md_content):
    """在Markdown内容中插入代码片段"""
    
    for snippet_id, snippet_info in CODE_SNIPPETS.items():
        print(f"处理代码片段: {snippet_id}")
        
        # 读取源代码
        code = read_file_lines(
            snippet_info['file'],
            snippet_info['start_line'],
            snippet_info['end_line']
        )
        
        if code is None:
            print(f"  跳过: 无法读取源文件")
            continue
        
        # 创建代码块
        code_block = snippet_info['title'] + '\n'
        code_block += create_code_block(
            code,
            snippet_info['language'],
            snippet_info['description']
        )
        
        # 根据snippet_id确定插入位置
        if snippet_id == "file_deduplication":
            # 在"文件去重机制"章节后插入
            pattern = r'(\*\*存储优化效果\*\*:.*?节省存储空间)'
            replacement = r'\1\n\n' + code_block
            md_content = re.sub(pattern, replacement, md_content, flags=re.DOTALL)
            
        elif snippet_id == "chunk_upload_check":
            # 在"分片上传流程"章节后插入
            pattern = r'(支持断点续传，提升大文件上传的容错性)'
            replacement = r'\1\n\n' + code_block
            md_content = re.sub(pattern, replacement, md_content)
            
        elif snippet_id == "chunk_merge":
            # 在chunk_upload_check后插入
            pattern = r'(检查文件是否已存在\(秒传\)或已上传的分片\(断点续传\)。\n```\n)'
            replacement = r'\1\n' + code_block
            md_content = re.sub(pattern, replacement, md_content)
            
        elif snippet_id == "range_download":
            # 在"断点续传"章节后插入
            pattern = r'(返回206状态码和Content-Range响应头)'
            replacement = r'\1\n\n' + code_block
            md_content = re.sub(pattern, replacement, md_content)
            
        elif snippet_id == "storage_quota_check":
            # 在"容量检查流程"章节后插入  
            pattern = r'(使用率 = \(已用容量 / 总配额\) × 100%)'
            replacement = r'\1\n\n' + code_block
            md_content = re.sub(pattern, replacement, md_content)
            
        elif snippet_id == "smart_delete":
            # 在"智能删除策略"章节后插入
            pattern = r'(只有没有任何引用时才删除物理文件)'
            replacement = r'\1\n\n' + code_block
            md_content = re.sub(pattern, replacement, md_content)
            
        elif snippet_id == "frontend_chunk_upload":
            # 在前端分片上传说明后插入
            pattern = r'(前端大文件分片上传实现)'
            if pattern not in md_content:
                # 如果找不到，插入到"分片上传"章节
                pattern = r'(### 4\.2 文件上传功能)'
                if re.search(pattern, md_content):
                    replacement = r'\1\n\n' + code_block
                    md_content = re.sub(pattern, replacement, md_content, count=1)
            
        elif snippet_id == "security_config":
            # 在"安全架构设计"章节后插入
            pattern = r'(### 3\.4 安全架构设计)'
            replacement = r'\1\n\n' + code_block
            md_content = re.sub(pattern, replacement, md_content, count=1)
            
        elif snippet_id == "router_guard":
            # 在security_config后插入
            pattern = r'(Spring Security配置，实现JWT认证和CORS支持。\n```\n)'
            replacement = r'\1\n' + code_block
            md_content = re.sub(pattern, replacement, md_content)
        
        print(f"  ✓ 已插入")
    
    return md_content

def main():
    """主函数"""
    print("=" * 60)
    print("为Markdown报告添加源代码片段")
    print("=" * 60)
    print()
    
    # 文件路径
    script_dir = os.path.dirname(os.path.abspath(__file__))
    input_file = os.path.join(script_dir, "oss-project-analysis-report.md")
    output_file = os.path.join(script_dir, "oss-project-analysis-report-enhanced.md")
    
    # 检查输入文件
    if not os.path.exists(input_file):
        print(f"❌ 找不到输入文件: {input_file}")
        return False
    
    print(f"📂 输入文件: {input_file}")
    print(f"📂 输出文件: {output_file}")
    print()
    
    # 读取原始Markdown
    print("读取原始报告...")
    with open(input_file, 'r', encoding='utf-8') as f:
        md_content = f.read()
    print(f"✓ 已读取 {len(md_content)} 字符")
    print()
    
    # 插入代码片段
    print("插入代码片段...")
    enhanced_content = insert_code_snippets(md_content)
    print()
    
    # 保存增强版
    print("保存增强版报告...")
    with open(output_file, 'w', encoding='utf-8') as f:
        f.write(enhanced_content)
    print(f"✓ 已保存到: {output_file}")
    print()
    
    # 统计信息
    original_lines = md_content.count('\n')
    enhanced_lines = enhanced_content.count('\n')
    added_lines = enhanced_lines - original_lines
    
    print("=" * 60)
    print("完成统计:")
    print(f"  原始行数: {original_lines}")
    print(f"  增强行数: {enhanced_lines}")
    print(f"  新增行数: {added_lines}")
    print("=" * 60)
    print()
    print("🎉 报告增强完成！")
    print()
    print("下一步:")
    print("1. 查看增强版报告: oss-project-analysis-report-enhanced.md")
    print("2. 采集前端截图(参考'截图采集清单.md')")
    print("3. 生成Word文档: py generate_word.py")
    
    return True

if __name__ == "__main__":
    import sys
    success = main()
    sys.exit(0 if success else 1)

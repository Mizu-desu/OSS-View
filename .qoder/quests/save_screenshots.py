# -*- coding: utf-8 -*-
"""
OSS-View 截图保存助手
用于将剪贴板中的图片保存为指定的截图文件
"""

import os
import pyperclip
from PIL import Image
import time

def check_and_install_requirements():
    """检查并安装所需库"""
    try:
        import pyperclip
        from PIL import Image
        return True
    except ImportError:
        print("缺少必要的库，正在安装...")
        import subprocess
        import sys
        try:
            subprocess.check_call([sys.executable, "-m", "pip", "install", "pyperclip", "Pillow"])
            print("✓ 依赖库安装成功")
            return True
        except Exception as e:
            print(f"✗ 安装失败: {e}")
            print("请手动安装: pip install pyperclip Pillow")
            return False

def save_clipboard_image(filename):
    """保存剪贴板中的图片"""
    try:
        # 尝试从剪贴板获取图片
        image = pyperclip.paste()
        
        if isinstance(image, Image.Image):
            # 如果剪贴板中有图片对象
            image_path = os.path.join("screenshots", filename)
            image.save(image_path)
            print(f"✓ 已保存: {filename}")
            return True
        else:
            # 如果剪贴板中不是图片，尝试获取当前剪贴板状态
            print(f"⚠ 剪贴板中没有图片: {filename}")
            print("  请使用 Win + Shift + S 截图后立即运行此脚本")
            return False
    except Exception as e:
        print(f"✗ 保存失败 {filename}: {e}")
        return False

def main():
    print("=" * 60)
    print("OSS-View 截图保存助手")
    print("=" * 60)
    print()
    
    # 检查依赖
    if not check_and_install_requirements():
        return False
    
    # 截图清单
    screenshots = [
        "01-登录界面.png",
        "02-文件管理主界面.png", 
        "03-文件上传对话框.png",
        "04-文件上传进度.png",
        "05-图片预览.png",
        "06-视频预览.png"
    ]
    
    print("需要保存的截图:")
    for i, filename in enumerate(screenshots, 1):
        print(f"  {i}. {filename}")
    print()
    
    print("操作说明:")
    print("1. 按照截图顺序，使用 Win + Shift + S 进行截图")
    print("2. 每次截图后立即运行此脚本保存当前剪贴板图片")
    print("3. 或者将已有的截图文件复制到剪贴板")
    print()
    
    while True:
        print("请选择操作:")
        print("  1. 保存当前剪贴板图片")
        print("  2. 查看screenshots目录现有文件")
        print("  3. 退出")
        
        choice = input("\n请输入选择 (1-3): ").strip()
        
        if choice == "1":
            print("\n请选择要保存的截图类型:")
            for i, filename in enumerate(screenshots, 1):
                print(f"  {i}. {filename}")
            
            try:
                img_choice = int(input("\n请输入截图编号: "))
                if 1 <= img_choice <= len(screenshots):
                    filename = screenshots[img_choice - 1]
                    success = save_clipboard_image(filename)
                    if success:
                        print(f"  已保存: {filename}")
                else:
                    print("  无效的编号")
            except ValueError:
                print("  请输入有效的数字")
        
        elif choice == "2":
            print("\n当前screenshots目录文件:")
            screenshot_dir = "screenshots"
            if os.path.exists(screenshot_dir):
                files = os.listdir(screenshot_dir)
                if files:
                    for file in files:
                        print(f"  - {file}")
                else:
                    print("  目录为空")
            else:
                print("  目录不存在")
        
        elif choice == "3":
            print("\n退出助手")
            break
        
        else:
            print("  无效选择")
        
        print()

if __name__ == "__main__":
    main()
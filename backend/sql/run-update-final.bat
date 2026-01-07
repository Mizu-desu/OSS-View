@echo off
mysql -uroot -pzhusirui1701 -D OSS < c:\Users\0\Desktop\OSS-View\backend\sql\update-password-final.sql
mysql -uroot -pzhusirui1701 -D OSS -e "SELECT username, LENGTH(password) as len FROM sys_user;"

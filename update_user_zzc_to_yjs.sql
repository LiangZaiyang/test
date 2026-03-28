-- ============================================
-- 更新数据库中的用户名和密码
-- 将用户名 zzc 改为 YJS，密码 zzc 改为 yjs
-- ============================================

USE webshop;

-- 更新用户名为 zzc 的用户的用户名和密码
UPDATE `user`
SET 
    `username` = 'YJS',
    `password` = 'yjs'
WHERE `username` = 'zzc';

-- 验证更新结果
SELECT userid, username, password, type 
FROM `user` 
WHERE username = 'YJS' OR username = 'zzc';

-- 说明：
-- 1. 此脚本会将所有用户名为 'zzc' 的用户更新为用户名 'YJS'，密码 'yjs'
-- 2. 如果数据库中有多个用户名为 'zzc' 的用户，都会被更新
-- 3. 执行前请先备份数据库
-- 4. 执行后可以通过 SELECT 语句验证更新结果


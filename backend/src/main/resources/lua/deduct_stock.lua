-- 原子库存预扣减 Lua 脚本
-- KEYS[1]: inventory key (e.g., "inventory:product:{id}")
-- ARGV[1]: requested quantity
-- 返回值: 1=成功扣减, 0=库存不足

local key = KEYS[1]
local requested = tonumber(ARGV[1])

local current = tonumber(redis.call('GET', key) or '0')
if current >= requested then
    redis.call('DECRBY', key, requested)
    return 1
else
    return 0
end

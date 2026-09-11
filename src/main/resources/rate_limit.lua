local key = KEYS[1]
local now = tonumber(ARGV[1])
local window = tonumber(ARGV[2])
local limit = tonumber(ARGV[3])
local request_id = ARGV[4]

-- Remove requests older than the rolling window
redis.call('ZREMRANGEBYSCORE', key, 0, now - window)

-- Count requests currently in the window
local count = redis.call('ZCARD', key)

-- Reject if limit has already been reached
if count >= limit then
    return 0
end

-- Add this request
redis.call('ZADD', key, now, request_id)

-- Keep the key for cleanup
redis.call('EXPIRE', key, math.ceil(window / 1000))

return 1
#!/bin/bash

echo "====================================="
echo "Event Dashboard Verification"
echo "====================================="
echo ""

echo "1. Checking database events..."
echo ""
echo "Events by Organizer:"
sqlite3 data/event_system.db << EOF
.mode column
.headers on
SELECT 
    u.id as organizer_id,
    u.username,
    e.id as event_id,
    e.title,
    e.category,
    e.is_active
FROM users u
LEFT JOIN events e ON u.id = e.organizer_id
WHERE u.role = 'ORGANIZER'
ORDER BY u.id, e.id;
EOF

echo ""
echo "2. Event counts by organizer:"
sqlite3 data/event_system.db << EOF
.mode column
.headers on
SELECT 
    u.id as organizer_id,
    u.username,
    COUNT(e.id) as event_count
FROM users u
LEFT JOIN events e ON u.id = e.organizer_id
WHERE u.role = 'ORGANIZER'
GROUP BY u.id, u.username;
EOF

echo ""
echo "====================================="
echo "Now run the application with: ./run.sh"
echo "Login credentials:"
echo "  - Username: organizer, Password: password"
echo "  - Username: girl, Password: (your password)"
echo "====================================="

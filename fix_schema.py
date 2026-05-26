import os
import re

directories = ['event-service', 'ticketing-service', 'payment-service', 'notification-service', 'auth-service']

for d in directories:
    path = os.path.join(d, 'src', 'main', 'resources', 'db', 'changelog', 'db.changelog-001-init.sql')
    if not os.path.exists(path):
        continue
    
    with open(path, 'r') as f:
        content = f.read()
    
    parts = content.split('CREATE TABLE ')
    new_parts = [parts[0]]
    
    for part in parts[1:]:
        table_name = part.split(' ')[0]
        
        block_end = part.find(');')
        if block_end == -1:
            block_end = len(part)
            
        block_content = part[:block_end]
        
        if 'tenant_id' not in block_content.lower():
            pk_match = re.search(r'(PRIMARY KEY,?\s*\n)', block_content, re.IGNORECASE)
            if pk_match:
                insert_pos = pk_match.end()
                part = part[:insert_pos] + "    tenant_id UUID,\n" + part[insert_pos:]
            else:
                print(f"Could not find PRIMARY KEY in {table_name}")
        new_parts.append(part)
        
    with open(path, 'w') as f:
        f.write('CREATE TABLE '.join(new_parts))
    print(f"Processed {path}")

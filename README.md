<!-- Setting up the application -->
1.docker compose down
2.docker compose build --no-cache
3.docker compose up -d
4.docker logs order-service -f

<!-- REST API-->
1.Create Order

POST: /api/orders

    {
    "customerId": "CUST12345",
    "items": [
        {
        "sku": "SKU001",
        "name": "Laptop",
        "quantity": 1,
        "unitPrice": 999.99
        },
        {
        "sku": "SKU002",
        "name": "Wireless Mouse",
        "quantity": 2,
        "unitPrice": 25.50
        }
    ]
    }

2.Fetch All Orders

GET: /api/orders

3.Fetch All orders filter by status

GET: /api/orders?status={status}

status=One of{CREATED, PENDING, PROCESSING, COMPLETED, SHIPPED, DELIVERED, CANCELLED, FAILED"}

4.Fetch order by orderid

GET: /api/orders/{orderid}

5.Cancel Order

PUT:/api/orders/{orderid}/cancel
    {
        "reason": "Better price available."
    }


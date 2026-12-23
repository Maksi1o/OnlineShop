# Online Shop

Console online shop written in Java 17. Customers can browse products, configure them, add them to the cart,
place orders with a discount code and get an invoice. All data is kept in memory.

## Requirements

- Java 17
- Maven

## How to run

Run one of the classes from `com.maksio.app` in your IDE:

| Class | What it does |
|---|---|
| `Main` | Starts the shop in the console |
| `ThreadsDemo` | Processes several orders concurrently |
| `AsyncDemo` | Processes orders asynchronously, including one that does not exist |

Discount code: `XMAS10` (-10%).

## Tests

```
mvn verify
```

Runs unit tests (`*Test`) and integration tests (`*IT`).

## Architecture

```
cli -> facade -> service -> repository / domain
```

- `domain` - entities that guard business rules
- `service` - application logic, returns DTOs
- `repository` - in-memory storage
- `facade` - single entry point to the shop
- `cli` - console menu

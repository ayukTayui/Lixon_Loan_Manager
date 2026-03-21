
---

## What Has Been Implemented

### Core Backend Layer
- DAO layer for database access
- Service layer for business rules
- Model classes for clients, debts, and transactions
- Utility classes for reusable functions
- Custom exception hierarchy

### Business Logic
- Client creation and management
- Debt creation and balance tracking
- Transaction recording
- Interest calculations
- Reporting and statement generation

### Data Handling
- MySQL persistence
- Prepared statements
- Soft delete support
- ENUM-based status handling
- Constraint-based validation

### Testing
- Manual JUnit 5 setup
- Passing unit tests for selected core classes

---

## What Is Not Yet Implemented

### UI and Presentation
- Console output formatting is still incomplete in some areas
- UI polish can be improved
- More readable report display is still needed

### Testing Coverage
- DAO layer is not fully tested
- Service layer coverage is still limited
- Integration tests are not yet in place
- End-to-end workflow tests are still missing

### Build and Packaging
- Maven migration has not yet been completed
- Dependency management is still manual
- No standard build pipeline yet

### Reporting Enhancements
- Export to CSV or PDF is not implemented
- Advanced report filters are not fully available
- More detailed analytics can still be added

### Additional Polish
- More documentation is needed
- Sample usage examples can be expanded
- Some utility and formatting features still need final implementation

---

## How to Run the Project

### Prerequisites
Make sure you have:

- Java 11 installed
- MySQL installed and running
- MySQL database created for the project
- MySQL JDBC driver available in the project libraries

### Database Setup
1. Create the MySQL database.
2. Configure the database connection properties.
3. Run the schema initialization script if available.
4. Ensure the tables for clients, debts, and transactions are created.

### Run from IDE
1. Open the project in IntelliJ IDEA or another Java IDE.
2. Make sure the MySQL connector is on the classpath.
3. Run the main application class.
4. Use the console menu to interact with the system.

### Run from Command Line
If you are running manually outside the IDE:
1. Compile the source files.
2. Include the `lib` directory and MySQL connector in the classpath.
3. Launch the main application class.

---

## Testing

The project includes JUnit 5 tests for core logic.

### Existing Tests
- Transaction model tests
- InterestService tests

### Test Focus
Current tests validate:
- interest calculation
- breakdown calculation
- basic input validation
- transaction behavior

### Future Testing Goals
- DAO tests with a test database or mocked connections
- service-level integration tests
- transaction workflow tests
- report generation tests

---

## Version Status

### Current Version
This project is currently at a functional **Version 2-style milestone** for a portfolio backend project.

### In Progress / Planned
- Maven migration
- expanded test coverage
- UI polish
- improved documentation
- additional reporting enhancements

---

## Design Decisions

This project intentionally uses:

- **JDBC over ORM** to keep the implementation direct and educational
- **DAO pattern** to isolate database logic
- **Service layer** to centralize business rules
- **Custom exceptions** for clearer error handling
- **Enum types** for safer domain modeling
- **Utility classes** for reusable logic

---

## Future Improvements

Planned next steps include:

- migrate to Maven
- expand unit and integration test coverage
- complete console formatting
- improve report output
- refine package structure and dependency injection
- add stronger documentation for setup and usage

---

## License

Add your preferred license here.

---

## Authors

**Aruk**
**AI Assistant**: Architecture consultation and code generation
## Support / Contributions

This project is open for learning, review, and improvement.

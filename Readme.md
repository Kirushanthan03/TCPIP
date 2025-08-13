trategy Pattern Components:
Strategy Interface: DatabaseStrategy - Defines the common interface with a save(Student student) method

Concrete Strategies:

MySqlStrategy - Implements database operations for MySQL

MongoStrategy - Implements database operations for MongoDB

Context Class: DatabaseContext - Maintains a reference to a strategy object and delegates the work to it

Client Usage: In Server.java, the strategy is selected dynamically based on the client request:
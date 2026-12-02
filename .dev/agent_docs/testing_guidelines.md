# Guidelines for implementing tests

* In addition to integration tests (SpringBootTest with full context) and unit tests, use sliced tests (`@WebMvcTest`, `@DataJdbcTest`) if relevant. For example, when adding a new controller or endpoint method add `@WebMvcTest` test that verifies its behavior.
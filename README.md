# Module Contracts in a Modular Monolith: the runnable example

This is the companion code for my InfoQ article, *Module Contracts in a Modular Monolith: Designing and Enforcing How Modules Talk to Each Other*. If you've read the article and want to see the ideas hold up in a real build, or you'd like to break a rule on purpose and watch the build catch you, this repo is for you.

The code is a small, fictitious banking application with four modules called Customers, Payments, Notifications and Reporting. It uses Java 21, Spring Boot and PostgreSQL, and everything in it maps back to a listing in the article.

## What you need

You need Java 21 and Maven, and that's it.

You don't need Docker or a local PostgreSQL install. The tests and the demo start a real PostgreSQL server inside the JVM using [embedded-postgres](https://github.com/zonkyio/embedded-postgres), and Maven downloads the binaries like any other dependency. It works on Linux, macOS (Intel and Apple Silicon) and Windows.

I chose a real PostgreSQL over an in-memory database on purpose. Two of the article's points depend on how PostgreSQL behaves. It checks a view's tables against the view owner's privileges, and it refuses to drop a column that a view uses. An in-memory stand-in wouldn't show you either one honestly.

## Running it

To run every test, including the architecture rules and the database checks:

```bash
mvn test
```

To watch the article's scenarios play out against the embedded database:

```bash
mvn spring-boot:test-run -Dspring-boot.run.profiles=demo \
    -Dspring-boot.run.main-class=com.example.bank.LocalDemoApplication
```

The demo places three holds and prints a month-end total. Keep an eye on the hold for the missing customer. It's saved with the reason `VERIFICATION_REJECTED:CUSTOMER_NOT_FOUND`, because the facade hands back a result where the old method would have thrown and quietly rolled back the payment's work.

If you'd rather use a PostgreSQL server of your own, set `DB_URL`, `DB_USER` and `DB_PASSWORD`, then run `mvn spring-boot:run -Dspring-boot.run.profiles=demo`.

## How the code is laid out

Each package directly under `com.example.bank` is a module. A package marked with `@ModuleContract` is the part of a module that other modules are allowed to use, and everything else is internal.

- **Customers** publishes `customers.api`, which holds the `CustomerVerification` facade, its `VerificationResult` and the `PendingTransfers` interface.
- **Payments** publishes `payments.api`, with the `PaymentOperations` facade, and `payments.events`, with the `PaymentSettled` event. It also publishes a read model as the database view `payments_contract.settled_payments_v1`.
- **Notifications** has no contract of its own. It listens for `PaymentSettled`.
- **Reporting** publishes `reporting.api` and reads its figures from the Payments view.

Each module also has its own database schema, so the database follows the same boundaries as the code.

## Finding each listing

- **The failure the article opens with** is `PaymentService.placeHoldUsingLegacyCheck`. `FacadeRollbackTest` shows it ending in an `UnexpectedRollbackException`, then shows the facade keeping the hold.
- **Listing 1, the facade**, is in `customers/api`, in `CustomerVerification`, `VerificationResult` and `CustomerId`.
- **Listing 2, the event and listener**, is `payments/events/PaymentSettled` and `notifications/internal/SettlementNotifier`. `SettlementNotifierTest` checks that the listener runs after commit, handles a repeated event once, and never runs for an event published outside a transaction.
- **Listing 3, the read model**, is the migration `V2__payments_read_model.sql`. `ReadModelBoundaryTest` connects as `reporting_reader` and shows the view working while a direct query on the Payments table fails.
- **Listing 4, the annotation**, is `com.example.architecture.ModuleContract`, applied in each contract package's `package-info.java`.
- **Listings 5 to 7, the three rules**, are in `ModuleRules`, and `ModuleContractsTest` runs them against the application.
- **Listing 8, freezing**, is `FrozenModuleContractsTest`. It's switched off here, because this codebase has nothing to freeze, and its comments walk you through turning it on.
- **Breaking the Customers and Payments cycle** happens through `customers.api.PendingTransfers`, which `payments.internal.PendingTransfersAdapter` implements.
- **Reading back a stored event** is `PaymentSettledCompatibilityTest`, using a saved copy in `src/test/resources/events`.

## Checking that the rules can fail

It's worth remembering that the rules can be wrong too. If the root package were mistyped, every rule would pass forever and nobody would notice. So `RuleSelfTest` runs the same three rules against a handful of fixture classes in `com.example.fixture`, each with one deliberate violation, and expects every rule to complain.

## Try breaking a rule

The quickest way to get a feel for this is to break something. Inject `CustomerRepository` into any class in `payments.internal` and run `mvn test`. `ModuleContractsTest` will name the class and the dependency that went around the contract. Moving the `Customer` entity into `customers.api` trips Rule 2, and having Customers call `PaymentOperations` directly trips Rule 3.

## Where the code differs from the article

I've kept the code as close to the listings as I could, with a few small differences.

- **The rules take the root package as a parameter.** The article uses a `ROOT` constant. The parameter is what lets `RuleSelfTest` run the same rules against the fixtures.
- **`SettlementNotifier.on` is `public`.** Spring calls event listeners and applies `@Async` through a proxy, and a public method is the dependable choice there.
- **The demo shares one connection pool.** In production I'd have Reporting connect as `reporting_reader`. `ReadModelBoundaryTest` connects that way, so you can see the boundary hold.
- **There's no outbox.** The listener runs after commit, so an event is lost if the application stops in between. The article covers closing that gap with an outbox table or Spring Modulith's event publication registry. I kept this example to plain Spring, but the listener is already idempotent, so either option slots in without changing it.

## About

Written by Omphile Matheolane. I write about modular architecture at [modularmonolith.io](https://modularmonolith.io/) and maintain [Modulith Rules](https://modularmonolith.io/), an open-source ArchUnit library for enforcing module boundaries. The code here doesn't depend on it.

# phone-number-frontend

## Overview

This frontend service enables users to validate and verify their
phone numbers. It generates a verification code, sends it via SMS,
and prompts the user to enter the code to complete verification.

### Using the frontend screens

Consumers who want to use the phone number entry and SMS code
verification screens provided by this service should initiate a
journey via the phone-number-verification backend service. Please
consult the
[phone-number-verification README](https://github.com/hmrc/phone-number-verification/blob/main/README.md)
for details on how to start a journey.

### Unit testing
To run the unit tests for the application, use the following command:

```bash
sbt test
```


### Integration testing
To run the integration tests, use the following command:

```bash
sbt it/test
```

### Code coverage

```bash
sbt clean coverage test it/test coverageReport
```

### Running locally
This frontend can be run locally by following these steps:

Run the startLocalServices.sh script to start the dependencies 
```bash
./startLocalServices.sh
```

Run the runLocal.sh file to start the frontend:- 
```bash
./runLocal.sh
```

In your browser goto http://localhost:6080/phone-number-verification/test-only/test-setup to see the test-only setup endpoint. This allows you to set up a journey with any parameters you want. The endpoint is prefilled with a simple working example but can be customised to test different scenarios.


### SBT Updates Plugin
This project uses the sbt-updates plugin to help manage dependency updates.
For more information on how to use the plugin, please refer to the documentation:

https://github.com/hmrc/platui/blob/main/docs/sbt-updates_plugin-usage.md#sbt-updates-plugin

To check all dependencies (libraries and plugins), the easiest way is to use the command below:

```bash
sbt ";dependencyUpdates; reload plugins; dependencyUpdates"
```

Keep in mind that the output will be split into two parts where the first one will have libraries and second plugins.


### Service manager profile
To run the service using the service manager, use the following command:

```bash
sm2 --start PHONE_NUMBER_ALL
```


### License

This code is open source software licensed under the [Apache 2.0 License](https://www.apache.org/licenses/LICENSE-2.0.html).

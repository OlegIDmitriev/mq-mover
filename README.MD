# mq-mover application

App for moving mq messages from one queue to another one

#### Requirements:
* _Java_ 25
* _gradle_ 9.1.0+

#### Configuration:
Default config is a spring boot yaml config file. You can create your own config file and made the app 
to use it (`--spring.config.location=file:/path/to/config`). Also, you can override a config by setting environment variables, other spring boot variable overriding options works as well. 
You need to set source and target brokers (it can be the same and can differ), and queue list

| property |                                            |
|----------|--------------------------------------------|
| type     | broker type - active, artemis, ibm, rabbit |
| url      | broker url                                 |
| username | user                                       |
| password | password                                   |
| channel  | channel (for ibm)                          |
| manager  | channel (for ibm)                          |

```yaml
brokers:
  source:
    type: active
    url: tcp://localhost:61616
    username:
    password: 
  target:
    type: artemis
    url: tcp://localhost:61616
    username:
    password:
```

List queues, _source_ - queue name of source broker - we will read a message from this queue and write the message to a target queue. 
If target and source queue the same we can omit target queue name
```yaml
queues:
  - source: INT.SOURCE1.REQ
    target: INT.TARGET1.REQ
  - source: INT.SOURCE2.REQ
```


#### Run
* build jar - `gradlew bootJar`
* run `java -jar build/libs/mq-mover.jar --spring.config.location=file:/path/to/config`
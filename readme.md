```xml
<!--			<plugin>-->
<!--				<groupId>com.sun.xml.ws</groupId>-->
<!--				<artifactId>jaxws-maven-plugin</artifactId>-->
<!--				<version>4.0.3</version>-->
<!--				<configuration>-->
<!--					<wsdlUrls>-->
<!--						<wsdlUrl>https://ics2wstest.ic3.com/commerce/1.x/transactionProcessor/CyberSourceTransaction_1.219.wsdl</wsdlUrl>-->
<!--					</wsdlUrls>-->
<!--					<keep>true</keep>-->
<!--					<packageName>com.cybersource.stub</packageName>-->
<!--					<sourceDestDir>src/main/java</sourceDestDir>-->
<!--				</configuration>-->
<!--				<executions>-->
<!--					<execution>-->
<!--						<goals><goal>wsimport</goal></goals>-->
<!--					</execution>-->
<!--				</executions>-->
<!--			</plugin>-->
```
去掉pom的插件注释， 然后执行 mvn clean generate-sources 生成cybersource 依赖的objects

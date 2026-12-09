# demo assurance

## run la stack

depuis la racine du projet :

- run le back => `mvn -q -pl assurance-api -am install -Dmaven.test.skip=true && mvn -q -pl assurance-api spring-boot:run`
- run le front => `cd ./front && pnpm dev`
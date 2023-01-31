#!/bin/ksh
./mvnw package || exit 1
cp target/Translator.jar ~/mindustry/config/mods/Translator.jar
cp target/Translator.jar ~/testserver/config/mods/Translator.jar

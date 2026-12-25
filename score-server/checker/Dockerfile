# The checker of the online highscores (../README.md). image.sh builds it, from check-installation.sh, this
# folder and game.jar, a player JAR of the checkout. No secret goes into the image: the key is mounted into
# the courier when it runs. Dependabot keeps the digest current.
FROM eclipse-temurin:25-jre-alpine@sha256:69c2a26e9894016e274c880fa542956d005b3755f84db765145185e87405bd89 AS game
RUN apk add --no-cache bash zip
COPY checker/common.sh game.jar /
RUN bash -c '. /common.sh && strip_game /game.jar' && chmod 644 /game.jar

FROM eclipse-temurin:25-jre-alpine@sha256:69c2a26e9894016e274c880fa542956d005b3755f84db765145185e87405bd89

# no program keeps a way to gain rights
RUN apk add --no-cache bash coreutils curl gpg jq openssl unzip zip && adduser -D -H -u 10001 checker && \
    find / -xdev -type f -perm /6000 -exec chmod a-s {} +

COPY check-installation.sh checker/common.sh checker/courier.sh checker/replay.sh checker/cloud.sh \
    checker/entrypoint.sh /opt/checker/
COPY --from=game /game.jar /opt/checker/micropolis.jar

USER 10001:10001
ENTRYPOINT ["/opt/checker/entrypoint.sh"]

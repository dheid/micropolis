# The checker of the online highscores (../README.md). Its build context is score-server/, because the daily
# check is the one of check-installation.sh there (Dockerfile.dockerignore). No secret goes into the image:
# the key is mounted into the courier when it runs. Dependabot keeps the digest current.
FROM eclipse-temurin:25-jre-alpine@sha256:69c2a26e9894016e274c880fa542956d005b3755f84db765145185e87405bd89

# no program keeps a way to gain rights
RUN apk add --no-cache bash coreutils curl jq openssl unzip zip && adduser -D -H -u 10001 checker && \
    find / -xdev -type f -perm /6000 -exec chmod a-s {} +

COPY check-installation.sh checker/common.sh checker/courier.sh checker/replay.sh checker/cloud.sh \
    checker/entrypoint.sh /opt/checker/

USER 10001:10001
ENTRYPOINT ["/opt/checker/entrypoint.sh"]

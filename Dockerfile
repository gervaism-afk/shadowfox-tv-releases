FROM debian:bookworm-slim
RUN apt-get update && apt-get install -y --no-install-recommends ca-certificates python3 git openssh-client openjdk-17-jdk-headless aapt apksigner && rm -rf /var/lib/apt/lists/* && useradd -m catalogue
ENV JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 ANDROID_HOME=/opt/android
WORKDIR /opt/catalogue
COPY --chown=catalogue:catalogue . .
RUN mkdir -p /opt/android/build-tools/35.0.0/lib && ln -s /usr/bin/aapt /opt/android/build-tools/35.0.0/aapt2 && ln -s /usr/share/java/apksigner.jar /opt/android/build-tools/35.0.0/lib/apksigner.jar && test -f /usr/share/java/apksigner.jar && chown catalogue:catalogue /opt/catalogue
USER catalogue
RUN javac -d checks Verify.java app/src/com/shadowfox/setup/CatalogSecurity.java && python3 -m py_compile worker.py && python3 test.py
CMD ["python3","-I","-u","worker.py"]

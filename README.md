# MC HTTP Mux

[![maven badge](https://maven.fallenbreath.me/api/badge/latest/releases/me/fallenbreath/http-mux)](https://maven.fallenbreath.me/#/releases/me/fallenbreath/http-mux)
[![License](https://img.shields.io/github/license/Fallen-Breath/mc-http-mux.svg)](LICENSE)

Multiplex HTTP requests on the Minecraft server port

It's a server-side library mod that provides APIs for other mods to serve HTTP requests on the same port as the Minecraft server

It requires no extra dependency and supports Fabric, Forge and NeoForge platforms

## Usage

Add the Maven repository and dependency in your `build.gradle`:

```groovy
repositories {
    maven {
        url = "https://maven.fallenbreath.me/releases"
    }
}

dependencies {
    // MC < 26.1
    modImplementation "me.fallenbreath:http-mux:0.4.0-mc<mcVersion>-<platform>"

    // MC >= 26.1
    implementation "me.fallenbreath:http-mux:0.4.0-mc<mcVersion>"
}
```

For example, for Minecraft `1.21.10` on Fabric:

```groovy
modImplementation "me.fallenbreath:http-mux:0.4.0-mc1.21.10-fabric"
```

Register an `HttpHandler` during mod initialization:

```java
HttpMux.register("my_mod", new HttpHandler() {
    @Override
    public boolean mayHandle(String method, String requestTarget) {
        return method.equals("GET") && requestTarget.equals("/hello");
    }

    @Override
    public Optional<FullHttpResponse> handle(SocketAddress remoteAddress, FullHttpRequest request) {
        ByteBuf content = Unpooled.copiedBuffer("Hello from Minecraft!", StandardCharsets.UTF_8);
        FullHttpResponse response = new DefaultFullHttpResponse(request.protocolVersion(), HttpResponseStatus.OK, content);
        response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/plain; charset=UTF-8");
        return Optional.of(response);
    }
});
```

## Supported Versions

Artifact version suffix: `-mc<mcVersion>-<platform>` for MC `< 26.1`, or the universal `-mc26.1.2` for MC `>= 26.1`

| mcVersion | fabric | forge | neoforge |
| --------- | ------ | ----- | -------- |
| `1.14.4` | `[1.14, 1.15)` | - | - |
| `1.15.2` | `[1.15, 1.16)` | `1.15.2` | - |
| `1.16.5` | `[1.16, 1.17)` | `[1.16.1, 1.17)` | - |
| `1.17.1` | `[1.17, 1.18)` | `[1.17, 1.17.1]` | - |
| `1.18.2` | `[1.18, 1.19)` | `[1.18, 1.19)` | - |
| `1.19.2` | `[1.19, 1.19.3)` | `[1.19, 1.19.3)` | - |
| `1.19.4` | `[1.19.3, 1.20)` | `[1.19.3, 1.20)` | - |
| `1.20.1` | `[1.20, 1.20.2)` | `[1.20, 1.20.2)` | - |
| `1.20.2` | `[1.20.2, 1.20.5)` | `[1.20.2, 1.20.5)` | - |
| `1.20.6` | `[1.20.5, 1.21)` | `1.20.6` | `[1.20.5, 1.21)` |
| `1.21.3` | `[1.21, 1.21.4)` | `[1.21, 1.21.4)` | `[1.21, 1.21.4)` |
| `1.21.4` | `1.21.4` | `1.21.4` | `1.21.4` |
| `1.21.5` | `[1.21.5, 1.21.9)` | `[1.21.5, 1.21.9)` | `[1.21.5, 1.21.9)` |
| `1.21.10` | `[1.21.9, 1.22)` | `[1.21.9, 1.22)` | `[1.21.9, 1.22)` |
| `26.1.2` | `>= 26.1` | `>= 26.1` | `>= 26.1` |

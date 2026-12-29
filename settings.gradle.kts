rootProject.name = "torrentino"

include(
    "plugin-api",
    "core",
    "app",
    "plugins:source:lostfilm",
    "plugins:client:transmission",
    "plugins:notifier:telegram",
)

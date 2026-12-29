rootProject.name = "torrentino"

include(
    "plugin-api",
    "plugins:source:lostfilm",
    "plugins:client:transmission",
    "plugins:notifier:telegram",
)

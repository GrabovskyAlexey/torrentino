package torrentino.app

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication(scanBasePackages = ["torrentino"])
class TorrentinoApplication

fun main(args: Array<String>) {
    runApplication<TorrentinoApplication>(*args)
}

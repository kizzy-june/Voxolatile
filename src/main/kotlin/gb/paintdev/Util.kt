package gb.paintdev

import de.kizzyjune.System.ConsoleLogger
import de.kizzyjune.Throwables.Errors.SecurityError
import java.io.IOException
import de.kizzyjune.System.Util.readLine as readFileLine // Because I don't want to make my ownnnnn
import me.binarywriter.discordwebhooks.data.*

class Util {
    companion object {
        @JvmStatic
        @Throws(IOException::class)
        fun throwWebhookError(content: String) {
            val webhook = Webhook {
                this.username = "Voxolatile Error"
                this.content = content
            }
            webhook.send(errorWebhookUrl)
            ConsoleLogger.err("Error which has been sent to error webhook bitch: $content")
        }

        private var hasReadErrorWebhook = false
        private val errorWebhookUrl: String by lazy { readErrorWebhook() }

        private fun readErrorWebhook(): String {
            if (!hasReadErrorWebhook) {
                val url = readFileLine(".env", 5)
                hasReadErrorWebhook = true
                return url
            } else {
                val error = SecurityError("Tried to read getErrorWebhook() more than once")
                ConsoleLogger.handleThrowable(error, true)
                throw error
            }
        }
    }

}
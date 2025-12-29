import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import ru.yandex.praktikumchatapp.presentation.ChatViewModel
import ru.yandex.praktikumchatapp.presentation.Message

@ExperimentalCoroutinesApi
class ChatViewModelTest {

    private var testDispatcher: TestDispatcher = StandardTestDispatcher()

    private lateinit var viewModel: ChatViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = ChatViewModel(isWithReplies = false)
    }

    @After
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `send message should update state with MyMessage`() = runTest {
        val testMessage = "TestMessage"
        viewModel.sendMyMessage(testMessage)
        val state = viewModel.state.value
        assert(state.messages.size == 1)

        val message = state.messages.first()
        assert(message is Message.MyMessage)
        assert((message as Message.MyMessage).text == testMessage)
    }

    @Test
    fun testReceiveMessage_concurrentMessages() = runTest {
        val messagesToSend = (1..100).map { Message.MyMessage("Message $it") }

        val jobs = messagesToSend.map { message ->
            launch {
                viewModel.sendMyMessage(message.text)
            }
        }

        jobs.forEach { it.join() }

        val state = viewModel.state.value
        assert(state.messages.size == 100)

        val receivedTexts = state.messages
            .filterIsInstance<Message.MyMessage>()
            .map { it.text }
            .sortedBy { it.substringAfter("Message ").toInt() }

        assert(receivedTexts.size == 100)
        assert(receivedTexts[0] == "Message 1")
        assert(receivedTexts[99] == "Message 100")
    }
}
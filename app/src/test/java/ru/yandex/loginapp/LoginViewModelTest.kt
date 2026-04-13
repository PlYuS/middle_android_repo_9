package ru.yandex.loginapp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
    private lateinit var viewModel: LoginViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = LoginViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `login with empty fields sets EmptyFieldsError`() = runTest {
        viewModel.login("", "")

        assertEquals(LoginScreenState.EmptyFieldsError, viewModel.state.value)
    }

    @Test
    fun `login with invalid email sets EmailValidationError`() = runTest {
        viewModel.login(INVALID_EMAIL, VALID_PASSWORD)

        assertEquals(LoginScreenState.EmailValidationError, viewModel.state.value)
    }

    @Test
    fun `login with valid data sets Loading`() = runTest {
        viewModel.login(VALID_EMAIL, VALID_PASSWORD)

        testDispatcher.scheduler.runCurrent()

        assertEquals(LoginScreenState.Loading, viewModel.state.value)
    }

    @Test
    fun `login with valid data and wait sets Success`() = runTest {
        viewModel.login(VALID_EMAIL, VALID_PASSWORD)

        testDispatcher.scheduler.runCurrent()
        testDispatcher.scheduler.advanceTimeBy(WAIT_TIME)

        assertEquals(LoginScreenState.Success, viewModel.state.value)
    }

    companion object {
        private const val INVALID_EMAIL = "yandex_practicum@mail"
        private const val VALID_EMAIL = "yandex_practicum@mail.ru"
        private const val VALID_PASSWORD = "123456789"
        private const val WAIT_TIME = 5000L
    }
}
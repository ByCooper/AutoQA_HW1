import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class SeleniumTest {

    /**
     *Тест - Добавить товар через админку, выйти на витрину и проверить, что товар отображается
     */
    @Test
    @Tag("UI")
    void testGetAddToAdmin() {
        WebDriver driver = new ChromeDriver();
        driver.get("http://localhost:8080");

        //Авторизация в админке
        driver.findElement(By.xpath("//*[@class='btn-outline']")).click();
        driver.findElement(By.xpath("//input[@id='username']")).click();
        driver.findElement(By.xpath("//input[@id='username']")).sendKeys("admin");
        driver.findElement(By.xpath("//input[@id='password']")).click();
        driver.findElement(By.xpath("//input[@id='password']")).sendKeys("secret123");
        driver.findElement(By.xpath("//button[text()='Sign in']")).click();

        //Добвление товара
        driver.findElement(By.xpath("//input[@id='n-name']")).click();
        driver.findElement(By.xpath("//input[@id='n-name']")).sendKeys("Selenium");
        driver.findElement(By.xpath("//input[@id='n-price']")).click();
        driver.findElement(By.xpath("//input[@id='n-price']")).sendKeys("125");
        driver.findElement(By.xpath("//button[text()='Создать']")).click();

        //Переход на витрину
        driver.findElement(By.xpath("//a")).click();
        driver.navigate().refresh();

        //Проверка
        Assertions.assertThat(driver.findElement(By.xpath("//div[@data-name='Selenium']//h4")).getText())
                .as("Expected Well Done")
                .isEqualTo("Selenium");

        driver.quit();
    }

    /**
     * Тест - Добавить товар в корзину и проверить, что он отображается в корзине
     */
    @Test
    @Tag("UI")
    void testGetAddToBasket() {
        WebDriver driver = new ChromeDriver();
        driver.get("http://localhost:8080");

        //Добавление товара в корзину
        driver.findElement(By.xpath("//button[@data-name='Selenium']")).click();

        //Проверка добавления товара через нотификацию
        Assertions.assertThat(driver.findElement(By.xpath("//div[@class='toast']")).getText())
                .as("Expected Well Done")
                .isEqualTo("Selenium (1 шт.) добавлен в корзину");

        //Переход в корзину
        driver.findElement(By.xpath("//button[@id='open-cart-btn']")).click();

        //Проверка наличия добавленого товара в модальном окне
        Assertions.assertThat(driver.findElement(By.xpath("//div//b")).getText())
                .as("Expected Well Done")
                .isEqualTo("Selenium");

        driver.quit();
    }

    /**
     * Тест - Попытаться войти в админку с неверным логином и паролем
     */
    @Test
    @Tag("UI")
    void testGetInAdminWrong() {
        WebDriver driver = new ChromeDriver();
        driver.get("http://localhost:8080");

        //Авторизация в админке с неверным паролем
        driver.findElement(By.xpath("//*[@class='btn-outline']")).click();
        driver.findElement(By.xpath("//input[@id='username']")).click();
        driver.findElement(By.xpath("//input[@id='username']")).sendKeys("admin");
        driver.findElement(By.xpath("//input[@id='password']")).click();
        driver.findElement(By.xpath("//input[@id='password']")).sendKeys("secret132");
        driver.findElement(By.xpath("//button[text()='Sign in']")).click();

        //Проверка отображения элемента "alert"
        Assertions.assertThat(driver.findElement(By.xpath("//div[@role='alert']")).getAttribute("role"))
                .as("Expected tag=role")
                .isEqualTo("alert");

        //Проверка отображения сообщения об ошибке авторизации
        Assertions.assertThat(driver.findElement(By.xpath("//div[@role='alert']")).getText())
                .as("Expected: Неверные учетные данные пользователя")
                .isEqualTo("Неверные учетные данные пользователя");

        //Авторизация в админке с неверным логином
        driver.findElement(By.xpath("//input[@id='username']")).click();
        driver.findElement(By.xpath("//input[@id='username']")).sendKeys("atmin");
        driver.findElement(By.xpath("//input[@id='password']")).click();
        driver.findElement(By.xpath("//input[@id='password']")).sendKeys("secret123");
        driver.findElement(By.xpath("//button[text()='Sign in']")).click();

        //Проверка отображения элемента "alert"
        Assertions.assertThat(driver.findElement(By.xpath("//div[@role='alert']")).getAttribute("role"))
                .as("Expected tag=role")
                .isEqualTo("alert");

        //Проверка отображения сообщения об ошибке авторизации
        Assertions.assertThat(driver.findElement(By.xpath("//div[@role='alert']")).getText())
                .as("Expected: Неверные учетные данные пользователя")
                .isEqualTo("Неверные учетные данные пользователя");

        driver.quit();
    }


    /**
     * Тест - Проверить сохранение товаров в корзине после обновления страницы
     */
    @Test
    @Tag("UI")
    void testGetSaveToBasket() {
        WebDriver driver = new ChromeDriver();
        driver.get("http://localhost:8080");

        //Добавить товар с именем Selenium
        driver.findElement(By.xpath("//button[@data-name='Selenium']")).click();

        //Проверить возникновение нотификации о добавлении товара в корзину
        Assertions.assertThat(driver.findElement(By.xpath("//div[@class='toast']")).getText())
                .as("Expected Well Done")
                .isEqualTo("Selenium (1 шт.) добавлен в корзину");

        //Перейти в корзину
        driver.findElement(By.xpath("//button[@id='open-cart-btn']")).click();

        //Проверить наличие товара в корзине
        Assertions.assertThat(driver.findElement(By.xpath("//div//b")).getText())
                .as("Expected Well Done")
                .isEqualTo("Selenium");

        //Закрыть модальное окно корзины
        driver.findElement(By.xpath("//span[@id='close-modal']")).click();

        //Обновить страницу
        driver.navigate().refresh();

        //Перейти в корзину
        driver.findElement(By.xpath("//button[@id='open-cart-btn']")).click();

        //Проверить наполнение корзины
        Assertions.assertThat(driver.findElement(By.xpath("//div[@id='cart-items']")).getText())
                .as("Ожидается пустая корзина")
                .isEmpty();

        driver.quit();
    }
}

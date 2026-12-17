
import com.codeborne.selenide.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.Objects;
import java.util.Properties;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class SelenideTest {

    static ProjectWithRESTAssuredTest api = new ProjectWithRESTAssuredTest();

    private static final Logger log = LoggerFactory.getLogger(SelenideTest.class);
    private static String baseUrl;
    private static String oneProduct;
    private static String login;
    private static String password;
    private static String oneProductPrice;
    private static String browserType;

    @BeforeAll
    static void loadConfig() throws Exception {
        Properties props = new Properties();
        try(InputStream is = SelenideTest.class.getClassLoader()
                .getResourceAsStream("Configuration.properties")) {
            assertNotNull(is, "Not found properties");
            props.load(is);
        }
        baseUrl = props.getProperty("base.url");
        oneProduct = props.getProperty("nameOneProduct");
        oneProductPrice = props.getProperty("priceOneProduct");
        login = props.getProperty("login");
        password = props.getProperty("password");
        browserType = props.getProperty("browser.name");
    }

    @BeforeEach
    void setup() {
        log.info("Start autotest");
        Configuration.browser = browserType;
        open(baseUrl);

    }

    @AfterEach
    void close() {
        closeWebDriver();
        log.info("Final autotest");
    }

    /**
     * Возникающая нотификация при добавлении товара
     */
    SelenideElement notificationAdd = $x("//div[@class='toast']");
    /**
     * Кнопка Корзина
     */
    SelenideElement basket = $x("//button[@id='open-cart-btn']");
    /**
     * Кнопка Администрирование
     */
    SelenideElement auth = $x("//*[@class='btn-outline']");
    /**
     * Кнопка Sign In/Войти в УЗ
     */
    SelenideElement singIn = $x("//button[text()='Sign in']");
    /**
     * Кнопка создать (товар)
     */
    SelenideElement create = $x("//button[text()='Создать']");

    /**
     * Тест - Добавить товар через админку, выйти на витрину и проверить, что товар отображается
     */
    @Test
    @Tag("UI")
    void testGetAddToAdmin() {

        //Авторизация в админке
        auth.click();
        $x("//input[@id='username']").click();
        System.out.println(login);
        $x("//input[@id='username']").sendKeys(login);
        $x("//input[@id='password']").click();
        System.out.println(password);
        $x("//input[@id='password']").sendKeys(password);
        singIn.click();

        //Добвление товара
        $x("//input[@id='n-name']").click();
        $x("//input[@id='n-name']").sendKeys(oneProduct);
        System.out.println(oneProduct);
        $x("//input[@id='n-price']").click();
        $x("//input[@id='n-price']").sendKeys(oneProductPrice);
        create.click();

        //Переход на витрину
        $x("//a").click();
        refresh();

        //Проверка добавленного товара на витрине
        $x("//div[@data-name='Selenium']//h4").should(text(oneProduct));

    }

    /**
     * Тест - Добавить товар в корзину и проверить, что он отображается в корзине
     */
    @Test
    @Tag("UI")
    void testGetAddToBasket() {

        //Добавление товара в корзину
        $x("//button[@data-name='Selenium']").click();

        //Проверка добавления товара через нотификацию
        notificationAdd.should(text("Selenium (1 шт.) добавлен в корзину"));

        //Переход в корзину
        basket.click();

        //Проверка наличия добавленого товара в модальном окне
        $x("//div//b").should(text("Selenium"));

    }

    /**
     * Тест - Попытаться войти в админку с неверным логином и паролем
     */
    @Test
    @Tag("UI")
    void testGetInAdminWrong() {

        //Авторизация в админке с неверным паролем
        auth.click();
        $x("//input[@id='username']").click();
        $x("//input[@id='username']").sendKeys("admin");
        $x("//input[@id='password']").click();
        $x("//input[@id='password']").sendKeys("secret132");
        singIn.click();

        //Проверка отображения элемента "alert"
        $x("//div[@role='alert']").should(attribute("role", "alert"));

        //Проверка отображения сообщения об ошибке авторизации
        $x("//div[@role='alert']").should(text("Неверные учетные данные пользователя"));

        //Авторизация в админке с неверным логином
        $x("//input[@id='username']").click();
        $x("//input[@id='username']").sendKeys("atmin");
        $x("//input[@id='password']").click();
        $x("//input[@id='password']").sendKeys("secret123");
        singIn.click();

        //Проверка отображения элемента "alert"
        $x("//div[@role='alert']").should(attribute("role", "alert"));

        //Проверка отображения сообщения об ошибке авторизации
        $x("//div[@role='alert']").should(text("Неверные учетные данные пользователя"));

    }


    /**
     * Тест - Проверить сохранение товаров в корзине после обновления страницы
     */
    @Test
    @Tag("UI")
    void testGetSaveToBasket() {

        //Добавить товар с именем Selenium
        $x("//button[@data-name='Selenium']").click();

        //Проверить возникновение нотификации о добавлении товара в корзину
        notificationAdd.should(text("Selenium (1 шт.) добавлен в корзину"));

        //Перейти в корзину
        basket.click();

        //Проверить наличие товара в корзине
        $x("//div//b").should(text("Selenium"));

        //Закрыть модальное окно корзины
        $x("//span[@id='close-modal']").click();

        //Обновить страницу
        refresh();

        //Перейти в корзину
        basket.click();

        //Проверить наполнение корзины
        $x("//div[@id='cart-items']").should(empty);

    }

    /**
     * Тест - Добавить в корзину товаров более чем на 300 рублей и нажать кнопку "Оформить заказ"
     * Проверить отображение JS Alert
     */
    @Test
    @Tag("UI")
    void testGetSaveToBasketOverFull() {

        //Добавить товар с именем Selenium
        $x("//button[@data-name='Хлеб']").click();

        //Проверить возникновение нотификации о добавлении товара в корзину
        notificationAdd.should(text("Хлеб (1 шт.) добавлен в корзину"));

        //Перейти в корзину
        basket.click();

        //Проверить наличие товара в корзине
        $x("//div//b").should(text("Хлеб"));

        //Нажать кнопку оформить заказ
        $x("//button[@id='makeOrder']").click();

        //Получить текст алерта
        System.out.println(switchTo().alert().getText());

        //Нажать кнопку Ок
        switchTo().alert().accept();

    }

    //ВЕБИНАР===========================================================================================================

    /**
     * Тест - Добавить в корзину 3 единицы товара и оплатить их (общая стоимость не должна превышать 300 рублей)
     * Проверить уведомление об обработке заказа
     */
    @Test
    @Tag("UI")
    void testGetSaveToBasketToPay() {

        //Добавить товар с именем Selenium
        $x("//button[@data-id='28' and contains(text(),'+')]").click();
        $x("//button[@data-id='28' and contains(text(),'+')]").click();
        $x("//button[@data-name='Fanta']").click();

        //Проверить возникновение нотификации о добавлении товара в корзину
        notificationAdd.should(text("Fanta (3 шт.) добавлен в корзину"));
        sleep(3000);

        //Перейти в корзину
        basket.click();

        //Проверить наличие товара в корзине
        $x("//div//b").should(text("Fanta"));

        //Нажать кнопку оформить заказ
        $x("//button[@id='makeOrder']").click();

        //Проверить возникновение нотификации об оформлении товара
        notificationAdd.should(text("Заказ принят в обработку!"));
        $x("//h1").should(text("Заказ успешно оформлен!"));

    }

    /**
     * Тест - Добавить в корзину несколько товаров и проверить, что общая цена в корзине считается корректно
     */
    @Test
    @Tag("UI")
    void testGetSaveToBasketToCheckSum() {

        //Добавить товар с именем Selenium
        $x("//button[@data-name='Fanta']").click();
        sleep(1000);
        $x("//button[@data-name='Selenium']").click();
        sleep(1000);
        $x("//button[@data-name='Стакан']").click();
        sleep(1000);

        //Проверить возникновение нотификации о добавлении товара в корзину
        notificationAdd.should(text("Fanta (1 шт.) добавлен в корзину"));
        notificationAdd.should(text("Selenium (1 шт.) добавлен в корзину"));
        notificationAdd.should(text("Стакан (1 шт.) добавлен в корзину"));

        //Перейти в корзину
        basket.click();

        //Проверить наличие товара в корзине
        $$x("//div//b").should(CollectionCondition.exactTextsCaseSensitive("Fanta", "Selenium", "Стакан"));

        //Проверить общую сумму в корзине
        $x("//span[@id='total-price']").should(text("380"));

    }

    /**
     * Тест - Войти в админку и добавить товар. Проверить уведомление после добавления товара
     */
    @Test
    @Tag("UI")
    void testGetAddToAdminCheckNotif() {

        try {
            //Авторизация в админке
            auth.click();
            $x("//input[@id='username']").click();
            $x("//input[@id='username']").sendKeys("admin");
            $x("//input[@id='password']").click();
            $x("//input[@id='password']").sendKeys("secret123");
            singIn.click();

            //Добвление товара
            $x("//input[@id='n-name']").click();
            $x("//input[@id='n-name']").sendKeys("Pepsi");
            $x("//input[@id='n-price']").click();
            $x("//input[@id='n-price']").sendKeys("100");
            create.click();

            //Проверить уведомление после добавления товара
            notificationAdd.should(visible);
            notificationAdd.should(text("Товар успешно добавлен!"));

        } finally {
            //Удаление тестовых данных
            $x("//a").click();
            refresh();
            int clean = Integer.parseInt(Objects.requireNonNull($x("//div[@data-name='Pepsi']").getAttribute("data-id")));
            Response response = given()
                    .spec(api.reqSpecAuth)
                    .pathParam("id", clean)
                    .when()
                    .delete("/goods/{id}");

        }

    }

    /**
     * Войти в админку и отредактировать товар. Выйти на список товаров и проверить, что изменения применились
     */
    @Test
    @Tag("UI")
    void update() {

        //Авторизация в админке и редактирование товара
        Response response = given()
                .spec(api.reqSpecAuth)
                .body("""
                        {
                        "name" : "Хлеб",
                        "price": 200.0
                        }
                        """)
                .pathParam("id", 27)
                .when()
                .patch("/goods/{id}");

        //Обновить страницу
        refresh();

        //Проверить применение редактирования к товару
        $x("//div[@data-name='Хлеб']/div").should(text("200 ₽"));
    }
}


import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.DragAndDropOptions;
import com.codeborne.selenide.SelenideElement;
import groovy.util.logging.Slf4j;
import org.junit.jupiter.api.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.Properties;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@Slf4j
public class DnDTest {

    private static final Logger log = LoggerFactory.getLogger(DnDTest.class);
    private static String baseUrl;
    private static String browserType;

    @BeforeAll
    static void loadConfig() throws Exception {
        Properties props = new Properties();
        try(InputStream is = DnDTest.class.getClassLoader()
                .getResourceAsStream("Configuration.properties")) {
            assertNotNull(is, "Not found properties");
            props.load(is);
        }
        baseUrl = props.getProperty("base.url");
        browserType = props.getProperty("browser.name");
    }


    @BeforeEach
    void setup() {
        log.info("Start Autotest");
        Configuration.timeout = Long.parseLong(System.getProperty("timeout.global"));
        Configuration.browser = browserType;
        open(baseUrl);
    }

    @AfterEach
            void quit() {
        closeWebDriver();
        log.info("Final Autotest");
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
     * Тест - перетащить элемент в корзину с помощью Drag-and-Drop
     */
    @Test
    @Tag("UI")
    void testGetDragAndDrop() {

        //Переместить товар в корзину
        $x("//*[@class='product-card']").dragAndDrop(DragAndDropOptions.to(basket));

        //Проверить получение нотификации
        notificationAdd.should(visible);

        //Перейти в корзину
        basket.click();

        //Проверить наполнение корзины
        $x("//div[@id='cart-items']").shouldNot(empty);

    }


    /**
     * Тест - удалить добавленный элемент из корзины и проверить, что он там больше не отображается
     */
    @Test
    @Tag("UI")
    void testDeleteAndCheck() {

        SelenideElement cardProduct = $x("(//button[@class='btn'])[1]");
        SelenideElement secondCardProduct = $x("(//button[@class='btn'])[2]");
        String searchProduct = cardProduct.getAttribute("data-name");

        //Переместить товар в корзину
        cardProduct.click();
        secondCardProduct.click();

        //Проверить получение нотификации
        notificationAdd.should(visible);

        //Перейти в корзину
        basket.click();

        //Проверить наполнение корзины
        $x("//div[@id='cart-items']").shouldNot(empty);
        $x("//div[@class='cart-item'][.//b[contains(text(),'" + searchProduct + "')]]").should(visible);

        //Удалить добавленный товар
        $x("//div[@class='cart-item'][.//b[contains(text(),'" + searchProduct + "')]] //button[@data-action='remove']").click();

        //Проверить удаление товара из корзины
        $x("//div[@class='cart-item'][.//b[contains(text(),'" + searchProduct + "')]]").shouldNot(visible);

    }
}

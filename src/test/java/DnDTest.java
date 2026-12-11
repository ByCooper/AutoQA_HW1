
import com.codeborne.selenide.DragAndDropOptions;
import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;

public class DnDTest {

    @BeforeEach
    void setup() {
        open("http://localhost:8080");
    }

    @AfterEach
            void quit() {
        closeWebDriver();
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

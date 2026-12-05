import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

public class ProjectSelectorTest {

    /**
     * XPath-селектор "Список названий товаров"
     */
    @Test
    @Tag("selector")
    void testGetListProducts() {
        //*[@id='products-list']//div/h4
    }

    /**
     * XPath-селектор "Список цен товаров"
     */
    @Test
    @Tag("selector")
    void testGetListPrices() {
        //*[@id='products-list']//div/div[1]
    }

    /**
     * XPath-селектор "Название товара с ценой 25"
     */
    @Test
    @Tag("selector")
    void testGetNameProductPrice() {
        //*[contains(@data-price, '25')]//h4
    }

    /**
     * XPath-селектор "Цена товара с названием "Стакан""
     */
    @Test
    @Tag("selector")
    void testGetNameGlass() {
        //*[contains(@data-name, 'Стакан')]//div
    }

    /**
     * XPath-селектор "Список карточек товаров в корзине"
     */
    @Test
    @Tag("selector")
    void testGetListCardOfProducts() {
        //*[@class='modal-content']//div[@id='cart-items']
    }

    /**
     * CSS-селектор "Кнопка корзины"
     */
    @Test
    @Tag("selector")
    void testGetButtonBasket() {
        //[id='open-cart-btn']
    }
}

package com.foodorder.app.data.local

import com.foodorder.app.data.local.entity.Food

/**
 * Initial catalog. The `image` field is the drawable file name (without extension):
 * put image1.jpg ... image8.jpg in app/src/main/res/drawable/.
 */
object DummyData {
    val foods = listOf(
        Food(1, "Nasi Goreng Spesial", "Indonesian fried rice with chicken, fried egg, crackers and fresh pickles.", 28_000, "image1", "Rice", 4.8, 320),
        Food(2, "Ayam Geprek", "Crispy fried chicken smashed with fiery sambal, served with warm rice.", 25_000, "image2", "Chicken", 4.7, 410),
        Food(3, "Mie Goreng", "Stir-fried noodles with vegetables, egg and sweet soy sauce.", 22_000, "image3", "Noodles", 4.5, 280),
        Food(4, "Chicken Katsu", "Golden breaded chicken cutlet with katsu sauce and shredded cabbage.", 32_000, "image4", "Chicken", 4.9, 350),
        Food(5, "Beef Burger", "Juicy beef patty, melted cheese, lettuce and tomato in a toasted bun.", 38_000, "image5", "Snacks", 4.6, 260),
        Food(6, "Spaghetti", "Al dente spaghetti tossed in rich tomato sauce with beef and herbs.", 35_000, "image6", "Noodles", 4.4, 190),
        Food(7, "Es Teh", "Refreshing iced sweet tea, brewed fresh every day.", 8_000, "image7", "Drinks", 4.3, 520),
        Food(8, "Matcha Latte", "Creamy iced matcha latte with a smooth, earthy finish.", 24_000, "image8", "Drinks", 4.6, 300)
    )
}

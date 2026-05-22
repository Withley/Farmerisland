package com.farmerisland.config;

import com.farmerisland.domain.entity.*;
import com.farmerisland.domain.enums.OrderStatus;
import com.farmerisland.domain.enums.RoleName;
import com.farmerisland.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Component
@Profile("dev")
@RequiredArgsConstructor
public class DevDataSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final FarmerRepository farmerRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final ProductImageRepository productImageRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final ChatRepository chatRepository;
    private final MessageRepository messageRepository;
    private final NotificationRepository notificationRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            return;
        }

        Role consumerRole = roleRepository.save(Role.builder().name(RoleName.ROLE_CONSUMER).description("Consumer").build());
        Role farmerRole = roleRepository.save(Role.builder().name(RoleName.ROLE_FARMER).description("Farmer").build());
        Role adminRole = roleRepository.save(Role.builder().name(RoleName.ROLE_ADMIN).description("Admin").build());

        String hash = passwordEncoder.encode("Password123!");

        User admin = userRepository.save(User.builder().email("admin@farmerisland.az").passwordHash(hash)
                .firstName("Admin").lastName("EcoTrace").phone("+994501234567").locale("en")
                .roles(Set.of(adminRole)).build());

        User farmerUser1 = userRepository.save(User.builder().email("farmer1@greenvalley.az").passwordHash(hash)
                .firstName("Rashad").lastName("Mammadov").phone("+994501111111").locale("az")
                .roles(Set.of(farmerRole)).build());

        User farmerUser2 = userRepository.save(User.builder().email("farmer2@organicsteppe.az").passwordHash(hash)
                .firstName("Elena").lastName("Petrova").phone("+994502222222").locale("ru")
                .roles(Set.of(farmerRole)).build());

        User consumer = userRepository.save(User.builder().email("consumer@demo.az").passwordHash(hash)
                .firstName("Leyla").lastName("Hasanova").phone("+994503333333").locale("az")
                .roles(Set.of(consumerRole)).build());

        Farmer farmer1 = farmerRepository.save(Farmer.builder().user(farmerUser1).farmName("Green Valley Organic")
                .slug("green-valley-organic").description("Organic farm in Samaxi").location("Samaxi, Azerbaijan")
                .region("Samaxi").certified(true).approved(true).sustainabilityScore(new BigDecimal("92.5"))
                .ecoPractices("Crop rotation, compost fertilization, zero synthetic pesticides.").build());

        Farmer farmer2 = farmerRepository.save(Farmer.builder().user(farmerUser2).farmName("Organic Steppe Farm")
                .slug("organic-steppe-farm").description("Sustainable farm in Gence").location("Gence, Azerbaijan")
                .region("Gence").certified(true).approved(true).sustainabilityScore(new BigDecimal("88.0"))
                .ecoPractices("Regenerative grazing, cover crops, rainwater harvesting.").build());

        Category veg = categoryRepository.save(Category.builder().nameEn("Vegetables").nameAz("Terevez").nameRu("Ovoshi")
                .slug("vegetables").icon("leaf").sortOrder(1).build());
        Category honey = categoryRepository.save(Category.builder().nameEn("Honey & Bee").nameAz("Bal").nameRu("Med")
                .slug("honey").icon("bee").sortOrder(4).build());
        Category fruits = categoryRepository.save(Category.builder().nameEn("Fruits").nameAz("Meyve").nameRu("Frukty")
                .slug("fruits").icon("apple").sortOrder(2).build());
        Category dairy = categoryRepository.save(Category.builder().nameEn("Dairy").nameAz("Sud").nameRu("Molochnye")
                .slug("dairy").icon("milk").sortOrder(3).build());
        Category grains = categoryRepository.save(Category.builder().nameEn("Grains").nameAz("Taxil").nameRu("Zerno")
                .slug("grains").icon("wheat").sortOrder(5).build());

        Product p1 = saveProduct(farmer1, veg, "organic-tomatoes", "Organic Tomatoes", "Uzum bismis pomidor", "Organicheskie pomidory",
                new BigDecimal("4.50"), 120, new BigDecimal("94.0"), true, true,
                "https://images.unsplash.com/photo-1546094096-0df4bc3a2d08?w=800");
        Product p2 = saveProduct(farmer1, honey, "wildflower-honey", "Wildflower Honey", "Col ciceyi bali", "Med dikih cvetov",
                new BigDecimal("18.00"), 45, new BigDecimal("96.5"), true, true,
                "https://images.unsplash.com/photo-1587049352846-4a222e784d38?w=800");
        saveProduct(farmer1, fruits, "organic-apples", "Organic Apples", "Uzvi alma", "Organicheskie yabloki",
                new BigDecimal("3.20"), 200, new BigDecimal("91.0"), true, false,
                "https://images.unsplash.com/photo-1560806887-1e4cd0b6cbd6?w=800");
        saveProduct(farmer2, dairy, "grass-fed-yogurt", "Grass-Fed Yogurt", "Ot yemi ile qatiq", "Yogurt",
                new BigDecimal("5.80"), 80, new BigDecimal("89.5"), true, true,
                "https://images.unsplash.com/photo-1488477181946-6428a0291777?w=800");
        saveProduct(farmer2, grains, "ancient-grain-flour", "Ancient Grain Flour", "Qedim taxil uni", "Muka",
                new BigDecimal("7.50"), 60, new BigDecimal("93.0"), true, false,
                "https://images.unsplash.com/photo-1509440159596-0249088772ff?w=800");
        saveProduct(farmer2, veg, "rainbow-chard", "Rainbow Chard Bundle", "Goyerti destesi", "Mangold",
                new BigDecimal("2.90"), 90, new BigDecimal("90.0"), true, false,
                "https://images.unsplash.com/photo-1622206151226-18ca2c9e9f98?w=800");

        cartItemRepository.save(CartItem.builder().user(consumer).product(p1).quantity(2).build());
        cartItemRepository.save(CartItem.builder().user(consumer).product(p2).quantity(1).build());

        Order order = Order.builder().user(consumer).orderNumber("FI-20260501-001").status(OrderStatus.DELIVERED)
                .subtotal(new BigDecimal("27.00")).shippingFee(new BigDecimal("3.00")).total(new BigDecimal("30.00"))
                .shippingAddress("Baki, Nizami kuc. 45").build();
        OrderItem oi1 = OrderItem.builder().order(order).product(p1).farmer(farmer1).quantity(2)
                .unitPrice(new BigDecimal("4.50")).totalPrice(new BigDecimal("9.00")).build();
        OrderItem oi2 = OrderItem.builder().order(order).product(p2).farmer(farmer1).quantity(1)
                .unitPrice(new BigDecimal("18.00")).totalPrice(new BigDecimal("18.00")).build();
        order.getItems().add(oi1);
        order.getItems().add(oi2);
        orderRepository.save(order);

        Chat chat = chatRepository.save(Chat.builder().consumer(consumer).farmer(farmer1)
                .lastMessageAt(LocalDateTime.now()).build());
        messageRepository.save(Message.builder().chat(chat).sender(consumer).content("Salam! Pomidorlar movcuddurmu?")
                .readAt(LocalDateTime.now()).build());
        messageRepository.save(Message.builder().chat(chat).sender(farmerUser1)
                .content("Salam! Beli, teze partiya var.").build());

        notificationRepository.save(Notification.builder().user(consumer).title("Order Delivered")
                .message("Order FI-20260501-001 delivered.").type("ORDER").readFlag(true).link("/orders").build());
        notificationRepository.save(Notification.builder().user(farmerUser1).title("New Order")
                .message("New order received.").type("ORDER").link("/farmer/orders").build());
    }

    private Product saveProduct(Farmer farmer, Category cat, String slug, String nameEn, String nameAz, String nameRu,
                                BigDecimal price, int stock, BigDecimal eco, boolean approved, boolean featured, String imageUrl) {
        Product p = productRepository.save(Product.builder().farmer(farmer).category(cat).slug(slug)
                .nameEn(nameEn).nameAz(nameAz).nameRu(nameRu).descriptionEn("Fresh eco product from verified farm.")
                .price(price).stockQuantity(stock).ecoScore(eco).approved(approved).featured(featured)
                .productionMethod("Organic polyculture").chemicalUsageInfo("No synthetic pesticides.")
                .sustainabilityInfo("Low water footprint.").packagingType("Recyclable").farmOrigin(farmer.getFarmName())
                .harvestDate(LocalDate.now()).active(true).build());
        productImageRepository.save(ProductImage.builder().product(p).url(imageUrl).isPrimary(true).sortOrder(0).build());
        return p;
    }
}

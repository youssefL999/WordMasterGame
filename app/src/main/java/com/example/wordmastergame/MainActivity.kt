package com.example.wordmastergame

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random
import java.io.File
import java.net.URLEncoder

data class Word(
    val question: String,
    val answer: String,
    val language: String = "العربية"
)

// ============================================
// 📚 كلمات القاموس الافتراضية (10 كلمات فقط)
// ============================================
val defaultDictionaryWords = listOf(
    Word("مرحبا", "Hello", "English"),
    Word("شكرا", "Merci", "Français"),
    Word("نعم", "Oui", "Français"),
    Word("لا", "Non", "Français"),
    Word("Bonjour", "Hello", "English"),
    Word("Merci", "Thank you", "English"),
    Word("Hello", "مرحبا", "العربية"),
    Word("Thank you", "شكرا", "العربية"),
    Word("Hola", "Hello", "English"),
    Word("Gracias", "Thank you", "English")
)

// ============================================
// 🟢 المستوى السهل - 150 كلمة
// ============================================
val easyWords = listOf(
    Word("Cat", "قطة", "العربية"),
    Word("Dog", "كلب", "العربية"),
    Word("Bird", "طائر", "العربية"),
    Word("Fish", "سمكة", "العربية"),
    Word("Horse", "حصان", "العربية"),
    Word("Cow", "بقرة", "العربية"),
    Word("Sheep", "خروف", "العربية"),
    Word("Chicken", "دجاجة", "العربية"),
    Word("Duck", "بطة", "العربية"),
    Word("Rabbit", "أرنب", "العربية"),
    Word("Mouse", "فأر", "العربية"),
    Word("Elephant", "فيل", "العربية"),
    Word("Lion", "أسد", "العربية"),
    Word("Tiger", "نمر", "العربية"),
    Word("Bear", "دب", "العربية"),
    Word("Monkey", "قرد", "العربية"),
    Word("Snake", "ثعبان", "العربية"),
    Word("Frog", "ضفدع", "العربية"),
    Word("Whale", "حوت", "العربية"),
    Word("Dolphin", "دلفين", "العربية"),
    Word("Sun", "شمس", "العربية"),
    Word("Moon", "قمر", "العربية"),
    Word("Star", "نجمة", "العربية"),
    Word("Sky", "سماء", "العربية"),
    Word("Cloud", "سحابة", "العربية"),
    Word("Rain", "مطر", "العربية"),
    Word("Snow", "ثلج", "العربية"),
    Word("Wind", "ريح", "العربية"),
    Word("Tree", "شجرة", "العربية"),
    Word("Flower", "زهرة", "العربية"),
    Word("River", "نهر", "العربية"),
    Word("Mountain", "جبل", "العربية"),
    Word("Sea", "بحر", "العربية"),
    Word("Forest", "غابة", "العربية"),
    Word("Desert", "صحراء", "العربية"),
    Word("Lake", "بحيرة", "العربية"),
    Word("Island", "جزيرة", "العربية"),
    Word("Valley", "وادي", "العربية"),
    Word("Waterfall", "شلال", "العربية"),
    Word("Cave", "كهف", "العربية"),
    Word("House", "منزل", "العربية"),
    Word("Room", "غرفة", "العربية"),
    Word("Door", "باب", "العربية"),
    Word("Window", "نافذة", "العربية"),
    Word("Table", "طاولة", "العربية"),
    Word("Chair", "كرسي", "العربية"),
    Word("Bed", "سرير", "العربية"),
    Word("Kitchen", "مطبخ", "العربية"),
    Word("Bathroom", "حمام", "العربية"),
    Word("Garden", "حديقة", "العربية"),
    Word("Floor", "أرضية", "العربية"),
    Word("Wall", "جدار", "العربية"),
    Word("Roof", "سقف", "العربية"),
    Word("Stairs", "درج", "العربية"),
    Word("Balcony", "شرفة", "العربية"),
    Word("Garage", "مرآب", "العربية"),
    Word("Basement", "قبو", "العربية"),
    Word("Attic", "علية", "العربية"),
    Word("Fence", "سياج", "العربية"),
    Word("Apple", "تفاحة", "العربية"),
    Word("Orange", "برتقالة", "العربية"),
    Word("Banana", "موز", "العربية"),
    Word("Water", "ماء", "العربية"),
    Word("Milk", "حليب", "العربية"),
    Word("Bread", "خبز", "العربية"),
    Word("Rice", "أرز", "العربية"),
    Word("Meat", "لحم", "العربية"),
    Word("Egg", "بيضة", "العربية"),
    Word("Cheese", "جبن", "العربية"),
    Word("Chicken", "دجاج", "العربية"),
    Word("Fish", "سمك", "العربية"),
    Word("Juice", "عصير", "العربية"),
    Word("Coffee", "قهوة", "العربية"),
    Word("Tea", "شاي", "العربية"),
    Word("Sugar", "سكر", "العربية"),
    Word("Salt", "ملح", "العربية"),
    Word("Oil", "زيت", "العربية"),
    Word("Butter", "زبدة", "العربية"),
    Word("Honey", "عسل", "العربية"),
    Word("Shirt", "قميص", "العربية"),
    Word("Pants", "بنطلون", "العربية"),
    Word("Shoes", "حذاء", "العربية"),
    Word("Socks", "جوارب", "العربية"),
    Word("Hat", "قبعة", "العربية"),
    Word("Jacket", "سترة", "العربية"),
    Word("Dress", "فستان", "العربية"),
    Word("Skirt", "تنورة", "العربية"),
    Word("Tie", "ربطة عنق", "العربية"),
    Word("Belt", "حزام", "العربية"),
    Word("Gloves", "قفازات", "العربية"),
    Word("Scarf", "وشاح", "العربية"),
    Word("Coat", "معطف", "العربية"),
    Word("Suit", "بدلة", "العربية"),
    Word("Jeans", "جينز", "العربية"),
    Word("School", "مدرسة", "العربية"),
    Word("Teacher", "معلم", "العربية"),
    Word("Student", "طالب", "العربية"),
    Word("Book", "كتاب", "العربية"),
    Word("Pen", "قلم", "العربية"),
    Word("Pencil", "قلم رصاص", "العربية"),
    Word("Paper", "ورق", "العربية"),
    Word("Desk", "مكتب", "العربية"),
    Word("Class", "فصل", "العربية"),
    Word("Exam", "امتحان", "العربية"),
    Word("Homework", "واجب", "العربية"),
    Word("Lesson", "درس", "العربية"),
    Word("Board", "سبورة", "العربية"),
    Word("Eraser", "ممحاة", "العربية"),
    Word("Ruler", "مسطرة", "العربية"),
    Word("Father", "أب", "العربية"),
    Word("Mother", "أم", "العربية"),
    Word("Brother", "أخ", "العربية"),
    Word("Sister", "أخت", "العربية"),
    Word("Son", "ابن", "العربية"),
    Word("Daughter", "ابنة", "العربية"),
    Word("Grandfather", "جد", "العربية"),
    Word("Grandmother", "جدة", "العربية"),
    Word("Uncle", "عم", "العربية"),
    Word("Aunt", "خالة", "العربية"),
    Word("Cousin", "ابن عم", "العربية"),
    Word("Nephew", "ابن أخ", "العربية"),
    Word("Niece", "ابنة أخ", "العربية"),
    Word("Husband", "زوج", "العربية"),
    Word("Wife", "زوجة", "العربية"),
    Word("City", "مدينة", "العربية"),
    Word("Street", "شارع", "العربية"),
    Word("Market", "سوق", "العربية"),
    Word("Hospital", "مستشفى", "العربية"),
    Word("Bank", "بنك", "العربية"),
    Word("Restaurant", "مطعم", "العربية"),
    Word("Hotel", "فندق", "العربية"),
    Word("Park", "حديقة", "العربية"),
    Word("Store", "متجر", "العربية"),
    Word("Library", "مكتبة", "العربية"),
    Word("Museum", "متحف", "العربية"),
    Word("Theater", "مسرح", "العربية"),
    Word("Cinema", "سينما", "العربية"),
    Word("Station", "محطة", "العربية"),
    Word("Airport", "مطار", "العربية"),
    Word("Car", "سيارة", "العربية"),
    Word("Bus", "حافلة", "العربية"),
    Word("Train", "قطار", "العربية"),
    Word("Plane", "طائرة", "العربية"),
    Word("Ship", "سفينة", "العربية"),
    Word("Bicycle", "دراجة", "العربية"),
    Word("Motorcycle", "دراجة نارية", "العربية"),
    Word("Taxi", "تاكسي", "العربية"),
    Word("Metro", "مترو", "العربية"),
    Word("Helicopter", "مروحية", "العربية")
)

// ============================================
// 🟡 المستوى المتوسط - 175 كلمة
// ============================================
val mediumWords = listOf(
    Word("Beautiful", "جميل", "العربية"),
    Word("Intelligent", "ذكي", "العربية"),
    Word("Delicious", "لذيذ", "العربية"),
    Word("Brave", "شجاع", "العربية"),
    Word("Kind", "لطيف", "العربية"),
    Word("Generous", "كريم", "العربية"),
    Word("Patient", "صبور", "العربية"),
    Word("Honest", "صادق", "العربية"),
    Word("Loyal", "مخلص", "العربية"),
    Word("Happy", "سعيد", "العربية"),
    Word("Sad", "حزين", "العربية"),
    Word("Angry", "غاضب", "العربية"),
    Word("Calm", "هادئ", "العربية"),
    Word("Clever", "ماكر", "العربية"),
    Word("Friendly", "ودود", "العربية"),
    Word("Funny", "مضحك", "العربية"),
    Word("Lazy", "كسول", "العربية"),
    Word("Polite", "مهذب", "العربية"),
    Word("Proud", "فخور", "العربية"),
    Word("Shy", "خجول", "العربية"),
    Word("Strong", "قوي", "العربية"),
    Word("Weak", "ضعيف", "العربية"),
    Word("Wise", "حكيم", "العربية"),
    Word("Young", "شاب", "العربية"),
    Word("Old", "عجوز", "العربية"),
    Word("Love", "حب", "العربية"),
    Word("Peace", "سلام", "العربية"),
    Word("Hope", "أمل", "العربية"),
    Word("Joy", "فرح", "العربية"),
    Word("Sadness", "حزن", "العربية"),
    Word("Anger", "غضب", "العربية"),
    Word("Fear", "خوف", "العربية"),
    Word("Courage", "شجاعة", "العربية"),
    Word("Friendship", "صداقة", "العربية"),
    Word("Trust", "ثقة", "العربية"),
    Word("Patience", "صبر", "العربية"),
    Word("Gratitude", "امتنان", "العربية"),
    Word("Forgiveness", "غفران", "العربية"),
    Word("Compassion", "تعاطف", "العربية"),
    Word("Empathy", "تضامن", "العربية"),
    Word("Sympathy", "تعاطف", "العربية"),
    Word("Kindness", "لطف", "العربية"),
    Word("Generosity", "كرم", "العربية"),
    Word("Honesty", "صدق", "العربية"),
    Word("Loyalty", "إخلاص", "العربية"),
    Word("Doctor", "طبيب", "العربية"),
    Word("Engineer", "مهندس", "العربية"),
    Word("Lawyer", "محامي", "العربية"),
    Word("Journalist", "صحفي", "العربية"),
    Word("Artist", "فنان", "العربية"),
    Word("Musician", "موسيقي", "العربية"),
    Word("Pilot", "طيار", "العربية"),
    Word("Police", "شرطي", "العربية"),
    Word("Firefighter", "إطفائي", "العربية"),
    Word("Nurse", "ممرض", "العربية"),
    Word("Teacher", "مدرس", "العربية"),
    Word("Chef", "طباخ", "العربية"),
    Word("Driver", "سائق", "العربية"),
    Word("Builder", "بناء", "العربية"),
    Word("Farmer", "مزارع", "العربية"),
    Word("Fisherman", "صياد", "العربية"),
    Word("Tailor", "خياط", "العربية"),
    Word("Carpenter", "نجار", "العربية"),
    Word("Plumber", "سباك", "العربية"),
    Word("Electrician", "كهربائي", "العربية"),
    Word("Run", "يركض", "العربية"),
    Word("Walk", "يمشي", "العربية"),
    Word("Eat", "يأكل", "العربية"),
    Word("Drink", "يشرب", "العربية"),
    Word("Sleep", "ينام", "العربية"),
    Word("Read", "يقرأ", "العربية"),
    Word("Write", "يكتب", "العربية"),
    Word("Speak", "يتكلم", "العربية"),
    Word("Learn", "يتعلم", "العربية"),
    Word("Teach", "يعلم", "العربية"),
    Word("Swim", "يسبح", "العربية"),
    Word("Fly", "يطير", "العربية"),
    Word("Sing", "يغني", "العربية"),
    Word("Dance", "يرقص", "العربية"),
    Word("Draw", "يرسم", "العربية"),
    Word("Cook", "يطبخ", "العربية"),
    Word("Clean", "ينظف", "العربية"),
    Word("Work", "يعمل", "العربية"),
    Word("Play", "يلعب", "العربية"),
    Word("Travel", "يسافر", "العربية"),
    Word("Mountain", "جبل", "العربية"),
    Word("Ocean", "محيط", "العربية"),
    Word("River", "نهر", "العربية"),
    Word("Forest", "غابة", "العربية"),
    Word("Desert", "صحراء", "العربية"),
    Word("Island", "جزيرة", "العربية"),
    Word("Lake", "بحيرة", "العربية"),
    Word("Valley", "وادي", "العربية"),
    Word("Cave", "كهف", "العربية"),
    Word("Waterfall", "شلال", "العربية"),
    Word("Beach", "شاطئ", "العربية"),
    Word("Bridge", "جسر", "العربية"),
    Word("Tower", "برج", "العربية"),
    Word("Castle", "قلعة", "العربية"),
    Word("Palace", "قصر", "العربية"),
    Word("Temple", "معبد", "العربية"),
    Word("Church", "كنيسة", "العربية"),
    Word("Mosque", "مسجد", "العربية"),
    Word("Synagogue", "كنيس", "العربية"),
    Word("Shrine", "مزار", "العربية"),
    Word("Adventurous", "مغامر", "العربية"),
    Word("Mysterious", "غامض", "العربية"),
    Word("Courageous", "شجاع", "العربية"),
    Word("Compassionate", "متسامح", "العربية"),
    Word("Creative", "مبدع", "العربية"),
    Word("Ambitious", "طموح", "العربية"),
    Word("Determined", "مصمم", "العربية"),
    Word("Optimistic", "متفائل", "العربية"),
    Word("Pessimistic", "متشائم", "العربية"),
    Word("Curious", "فضولي", "العربية"),
    Word("Energetic", "نشيط", "العربية"),
    Word("Reliable", "موثوق", "العربية"),
    Word("Sincere", "مخلص", "العربية"),
    Word("Tolerant", "متسامح", "العربية"),
    Word("Humble", "متواضع", "العربية"),
    Word("Confident", "واثق", "العربية"),
    Word("Independent", "مستقل", "العربية"),
    Word("Responsible", "مسؤول", "العربية"),
    Word("Disciplined", "منضبط", "العربية"),
    Word("Organized", "منظم", "العربية"),
    Word("Science", "علوم", "العربية"),
    Word("Biology", "بيولوجيا", "العربية"),
    Word("Physics", "فيزياء", "العربية"),
    Word("Chemistry", "كيمياء", "العربية"),
    Word("Mathematics", "رياضيات", "العربية"),
    Word("Astronomy", "فلك", "العربية"),
    Word("Geology", "جيولوجيا", "العربية"),
    Word("Psychology", "علم نفس", "العربية"),
    Word("Philosophy", "فلسفة", "العربية"),
    Word("History", "تاريخ", "العربية"),
    Word("Geography", "جغرافيا", "العربية"),
    Word("Ecology", "علم البيئة", "العربية"),
    Word("Zoology", "علم الحيوان", "العربية"),
    Word("Botany", "علم النبات", "العربية"),
    Word("Anatomy", "تشريح", "العربية"),
    Word("Music", "موسيقى", "العربية"),
    Word("Painting", "رسم", "العربية"),
    Word("Sculpture", "نحت", "العربية"),
    Word("Photography", "تصوير", "العربية"),
    Word("Theater", "مسرح", "العربية"),
    Word("Cinema", "سينما", "العربية"),
    Word("Poetry", "شعر", "العربية"),
    Word("Literature", "أدب", "العربية"),
    Word("Ballet", "باليه", "العربية"),
    Word("Opera", "أوبرا", "العربية"),
    Word("Drama", "دراما", "العربية"),
    Word("Comedy", "كوميديا", "العربية"),
    Word("Tragedy", "مأساة", "العربية"),
    Word("Novel", "رواية", "العربية"),
    Word("Biography", "سيرة ذاتية", "العربية"),
    Word("Computer", "كمبيوتر", "العربية"),
    Word("Internet", "إنترنت", "العربية"),
    Word("Phone", "هاتف", "العربية"),
    Word("Tablet", "جهاز لوحي", "العربية"),
    Word("Robot", "روبوت", "العربية"),
    Word("Artificial", "ذكاء اصطناعي", "العربية"),
    Word("Virtual", "واقع افتراضي", "العربية"),
    Word("Cyber", "سيبراني", "العربية"),
    Word("Data", "بيانات", "العربية"),
    Word("Cloud", "سحابة", "العربية"),
    Word("Software", "برمجيات", "العربية"),
    Word("Hardware", "عتاد", "العربية"),
    Word("Network", "شبكة", "العربية"),
    Word("Server", "خادم", "العربية"),
    Word("Coding", "برمجة", "العربية"),
    Word("Algorithm", "خوارزمية", "العربية"),
    Word("Encryption", "تشفير", "العربية"),
    Word("Firewall", "جدار ناري", "العربية"),
    Word("Malware", "برامج ضارة", "العربية"),
    Word("Database", "قاعدة بيانات", "العربية")
)

// ============================================
// 🔴 المستوى الصعب - 175 كلمة
// ============================================
val hardWords = listOf(
    Word("Existentialism", "وجودية", "العربية"),
    Word("Metaphysics", "ما وراء الطبيعة", "العربية"),
    Word("Epistemology", "نظرية المعرفة", "العربية"),
    Word("Ontology", "أنطولوجيا", "العربية"),
    Word("Phenomenology", "فينومينولوجيا", "العربية"),
    Word("Aesthetics", "جماليات", "العربية"),
    Word("Logic", "منطق", "العربية"),
    Word("Ethics", "أخلاق", "العربية"),
    Word("Nihilism", "عدمية", "العربية"),
    Word("Absurdism", "عبثية", "العربية"),
    Word("Stoicism", "رواقية", "العربية"),
    Word("Epicureanism", "أبيقورية", "العربية"),
    Word("Skepticism", "شكوكية", "العربية"),
    Word("Idealism", "مثالية", "العربية"),
    Word("Materialism", "مادية", "العربية"),
    Word("Rationalism", "عقلانية", "العربية"),
    Word("Empiricism", "تجريبية", "العربية"),
    Word("Pragmatism", "براغماتية", "العربية"),
    Word("Utilitarianism", "نفعية", "العربية"),
    Word("Feminism", "نسوية", "العربية"),
    Word("Quantum", "كمي", "العربية"),
    Word("Neutrino", "نيوترينو", "العربية"),
    Word("Entropy", "إنتروبيا", "العربية"),
    Word("Synergy", "تآزر", "العربية"),
    Word("Paradigm", "نموذج", "العربية"),
    Word("Hypothesis", "فرضية", "العربية"),
    Word("Empirical", "تجريبي", "العربية"),
    Word("Theoretical", "نظري", "العربية"),
    Word("Molecular", "جزيئي", "العربية"),
    Word("Cellular", "خلوي", "العربية"),
    Word("Genetics", "علم الوراثة", "العربية"),
    Word("Meteorology", "علم الأرصاد", "العربية"),
    Word("Archaeology", "علم الآثار", "العربية"),
    Word("Paleontology", "علم الحفريات", "العربية"),
    Word("Anthropology", "علم الإنسان", "العربية"),
    Word("Linguistics", "علم اللغة", "العربية"),
    Word("Etymology", "علم أصول الكلمات", "العربية"),
    Word("Semantics", "علم المعاني", "العربية"),
    Word("Syntax", "النحو", "العربية"),
    Word("Morphology", "الصرف", "العربية"),
    Word("Melancholy", "كآبة", "العربية"),
    Word("Euphoria", "نشوة", "العربية"),
    Word("Apathy", "لامبالاة", "العربية"),
    Word("Empathy", "تعاطف", "العربية"),
    Word("Sympathy", "تعاطف", "العربية"),
    Word("Nostalgia", "حنين", "العربية"),
    Word("Serendipity", "صدفة سعيدة", "العربية"),
    Word("Epiphany", "وحي", "العربية"),
    Word("Catharsis", "تنفيس", "العربية"),
    Word("Zen", "زين", "العربية"),
    Word("Ambivalence", "تناقض", "العربية"),
    Word("Yearning", "شوق", "العربية"),
    Word("Longing", "حنين", "العربية"),
    Word("Despair", "يأس", "العربية"),
    Word("Ecstasy", "نشوة", "العربية"),
    Word("Grief", "حزن", "العربية"),
    Word("Remorse", "ندم", "العربية"),
    Word("Vengeance", "انتقام", "العربية"),
    Word("Gratitude", "امتنان", "العربية"),
    Word("Admiration", "إعجاب", "العربية"),
    Word("Ubiquitous", "منتشر في كل مكان", "العربية"),
    Word("Ineffable", "لا يوصف", "العربية"),
    Word("Pristine", "نقي", "العربية"),
    Word("Ethereal", "أثيري", "العربية"),
    Word("Mellifluous", "عذب", "العربية"),
    Word("Serene", "هادئ", "العربية"),
    Word("Tranquil", "ساكن", "العربية"),
    Word("Majestic", "مهيب", "العربية"),
    Word("Exquisite", "رائع", "العربية"),
    Word("Enigmatic", "غامض", "العربية"),
    Word("Luminous", "مضيء", "العربية"),
    Word("Resplendent", "مبهرج", "العربية"),
    Word("Effervescent", "متفجر", "العربية"),
    Word("Iridescent", "متلألئ", "العربية"),
    Word("Luminescent", "مضيء", "العربية"),
    Word("Incandescent", "متوهج", "العربية"),
    Word("Opulent", "فخم", "العربية"),
    Word("Sumptuous", "باذخ", "العربية"),
    Word("Grandiose", "مهيب", "العربية"),
    Word("Magnificent", "رائع", "العربية"),
    Word("Dichotomy", "انقسام", "العربية"),
    Word("Hegemony", "هيمنة", "العربية"),
    Word("Paradox", "مفارقة", "العربية"),
    Word("Quintessential", "جوهر", "العربية"),
    Word("Transcend", "يتجاوز", "العربية"),
    Word("Illuminate", "ينير", "العربية"),
    Word("Manifest", "يظهر", "العربية"),
    Word("Pervasive", "شامل", "العربية"),
    Word("Resilient", "مرن", "العربية"),
    Word("Sustainable", "مستدام", "العربية"),
    Word("Ambiguous", "غامض", "العربية"),
    Word("Contradictory", "متناقض", "العربية"),
    Word("Inevitable", "حتمي", "العربية"),
    Word("Ephemeral", "زائل", "العربية"),
    Word("Profound", "عميق", "العربية"),
    Word("Superficial", "سطحي", "العربية"),
    Word("Innovative", "مبتكر", "العربية"),
    Word("Revolutionary", "ثوري", "العربية"),
    Word("Pioneering", "رائد", "العربية"),
    Word("Visionary", "رؤيوي", "العربية"),
    Word("Inflation", "تضخم", "العربية"),
    Word("Deflation", "انكماش", "العربية"),
    Word("Capitalism", "رأسمالية", "العربية"),
    Word("Socialism", "اشتراكية", "العربية"),
    Word("Communism", "شيوعية", "العربية"),
    Word("Democracy", "ديمقراطية", "العربية"),
    Word("Bureaucracy", "بيروقراطية", "العربية"),
    Word("Monopoly", "احتكار", "العربية"),
    Word("Oligarchy", "أوليغارشية", "العربية"),
    Word("Meritocracy", "جدارة", "العربية"),
    Word("Globalization", "عولمة", "العربية"),
    Word("Privatization", "خصخصة", "العربية"),
    Word("Liberalization", "تحرير", "العربية"),
    Word("Protectionism", "حمائية", "العربية"),
    Word("Recession", "ركود", "العربية"),
    Word("Jurisdiction", "اختصاص", "العربية"),
    Word("Sovereignty", "سيادة", "العربية"),
    Word("Immunity", "حصانة", "العربية"),
    Word("Interim", "مؤقت", "العربية"),
    Word("Proxy", "وكيل", "العربية"),
    Word("Quorum", "نصاب", "العربية"),
    Word("Veto", "نقض", "العربية"),
    Word("Amnesty", "عفو", "العربية"),
    Word("Arbitration", "تحكيم", "العربية"),
    Word("Litigation", "تقاضي", "العربية"),
    Word("Constitution", "دستور", "العربية"),
    Word("Legislation", "تشريع", "العربية"),
    Word("Jurisprudence", "فقه", "العربية"),
    Word("Precedent", "سابقة", "العربية"),
    Word("Due process", "محاكمة عادلة", "العربية"),
    Word("Diagnosis", "تشخيص", "العربية"),
    Word("Prognosis", "توقعات", "العربية"),
    Word("Anatomy", "تشريح", "العربية"),
    Word("Physiology", "فسيولوجيا", "العربية"),
    Word("Pathology", "علم الأمراض", "العربية"),
    Word("Immunology", "علم المناعة", "العربية"),
    Word("Neurology", "علم الأعصاب", "العربية"),
    Word("Cardiology", "طب القلب", "العربية"),
    Word("Oncology", "علم الأورام", "العربية"),
    Word("Psychiatry", "طب نفسي", "العربية"),
    Word("Dermatology", "جلدية", "العربية"),
    Word("Ophthalmology", "طب العيون", "العربية"),
    Word("Orthopedics", "جراحة العظام", "العربية"),
    Word("Pediatrics", "طب الأطفال", "العربية"),
    Word("Geriatrics", "طب الشيخوخة", "العربية"),
    Word("Impressionism", "انطباعية", "العربية"),
    Word("Expressionism", "تعبيرية", "العربية"),
    Word("Surrealism", "سريالية", "العربية"),
    Word("Cubism", "تكعيبية", "العربية"),
    Word("Abstract", "تجريدي", "العربية"),
    Word("Renaissance", "عصر النهضة", "العربية"),
    Word("Baroque", "باروك", "العربية"),
    Word("Neoclassical", "كلاسيكية جديدة", "العربية"),
    Word("Romanticism", "رومانسية", "العربية"),
    Word("Modernism", "حداثة", "العربية")
)

class MainActivity : ComponentActivity() {

    private fun saveWords(context: Context, words: List<Word>) {
        try {
            val file = File(context.filesDir, "words.txt")
            file.writeText(words.joinToString("\n") { "${it.question},${it.answer},${it.language}" })
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadWords(context: Context): MutableList<Word> {
        try {
            val file = File(context.filesDir, "words.txt")
            if (!file.exists()) {
                return defaultDictionaryWords.toMutableList()  // ✅ 10 كلمات فقط
            }
            val lines = file.readLines()
            if (lines.isEmpty() || lines.size < 2) {
                return defaultDictionaryWords.toMutableList()
            }
            val words = mutableListOf<Word>()
            for (line in lines) {
                val parts = line.split(",")
                if (parts.size >= 2) {
                    val language = if (parts.size >= 3) parts[2].trim() else "العربية"
                    words.add(Word(parts[0].trim(), parts[1].trim(), language))
                }
            }
            return if (words.isNotEmpty()) words else defaultDictionaryWords.toMutableList()
        } catch (e: Exception) {
            return defaultDictionaryWords.toMutableList()
        }
    }

    private fun saveHighScore(context: Context, score: Int) {
        try {
            val currentHigh = loadHighScore(context)
            if (score > currentHigh) {
                val file = File(context.filesDir, "highscore.txt")
                file.writeText(score.toString())
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun loadHighScore(context: Context): Int {
        try {
            val file = File(context.filesDir, "highscore.txt")
            if (!file.exists()) return 0
            return file.readText().toIntOrNull() ?: 0
        } catch (e: Exception) {
            return 0
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val savedWords = loadWords(this)
        setContent {
            MaterialTheme {
                WordMasterApp(
                    initialWords = savedWords,
                    onSaveWords = { words -> saveWords(this, words) },
                    onSaveHighScore = { score -> saveHighScore(this, score) },
                    onLoadHighScore = { loadHighScore(this) },
                    context = this
                )
            }
        }
    }
}

@Composable
fun WordMasterApp(
    initialWords: MutableList<Word>,
    onSaveWords: (List<Word>) -> Unit,
    onSaveHighScore: (Int) -> Unit,
    onLoadHighScore: () -> Int,
    context: Context
) {
    var currentScreen by remember { mutableStateOf("selector") }
    var words by remember { mutableStateOf(initialWords) }
    var editingWord by remember { mutableStateOf<Word?>(null) }
    var editingIndex by remember { mutableIntStateOf(-1) }
    var highScore by remember { mutableIntStateOf(onLoadHighScore()) }
    var gameMode by remember { mutableStateOf("levels") }

    LaunchedEffect(words) {
        onSaveWords(words)
    }

    when {
        currentScreen == "selector" -> {
            GameModeSelector(
                words = words,
                highScore = highScore,
                gameMode = gameMode,
                onGameModeChange = { gameMode = it },
                onStartGame = { currentScreen = "game" },
                onOpenDictionary = { currentScreen = "dictionary" },
                onSaveHighScore = { score ->
                    if (score > highScore) {
                        highScore = score
                        onSaveHighScore(score)
                    }
                }
            )
        }
        currentScreen == "game" -> {
            QuizGame(
                words = words,
                highScore = highScore,
                gameMode = gameMode,
                onBack = { currentScreen = "selector" },
                onOpenDictionary = { currentScreen = "dictionary" },
                onSaveHighScore = { score ->
                    if (score > highScore) {
                        highScore = score
                        onSaveHighScore(score)
                    }
                }
            )
        }
        currentScreen == "dictionary" -> {
            DictionaryScreen(
                words = words,
                onBack = { currentScreen = "game" },
                onEditWord = { index ->
                    editingIndex = index
                    editingWord = words[index]
                    currentScreen = "edit"
                },
                onDeleteWord = { index ->
                    words = words.toMutableList().apply { removeAt(index) }
                    onSaveWords(words)
                },
                onAddWord = {
                    editingIndex = -1
                    editingWord = null
                    currentScreen = "edit"
                }
            )
        }
        currentScreen == "edit" -> {
            EditWordScreen(
                word = editingWord,
                index = editingIndex,
                onSave = { newWord ->
                    val newList = words.toMutableList()
                    if (editingIndex == -1) {
                        newList.add(newWord)
                    } else {
                        newList[editingIndex] = newWord
                    }
                    words = newList
                    onSaveWords(newList)
                    currentScreen = "dictionary"
                },
                onCancel = { currentScreen = "dictionary" },
                context = context
            )
        }
    }
}

@Composable
fun GameModeSelector(
    words: List<Word>,
    highScore: Int,
    gameMode: String,
    onGameModeChange: (String) -> Unit,
    onStartGame: () -> Unit,
    onOpenDictionary: () -> Unit,
    onSaveHighScore: (Int) -> Unit
) {
    // ✅ الكلمات المضافة = كل الكلمات - كلمات المستويات
    val levelWords = easyWords + mediumWords + hardWords
    val addedWords = words.filter { word ->
        !levelWords.any { it.question == word.question && it.answer == word.answer }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A0A1F), Color(0xFF1A1A3F))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "🎮 اختر وضع اللعب",
                color = Color(0xFF00FFCC),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(30.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .clickable { onGameModeChange("levels") }
                    .shadow(16.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = if (gameMode == "levels") Color(0xFF00CC66) else Color(0xFF2A2A4A)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📚", fontSize = 32.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("وضع المستويات", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("3 مستويات: سهل 🟢 - متوسط 🟡 - صعب 🔴", color = Color.Gray, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    if (gameMode == "levels") Text("✅", fontSize = 24.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .clickable { if (addedWords.size >= 4) onGameModeChange("custom") }
                    .shadow(16.dp, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(
                    containerColor = if (gameMode == "custom") Color(0xFF00CC66) else Color(0xFF2A2A4A)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("✏️", fontSize = 32.sp)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("وضع الكلمات المضافة", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "كلماتك الخاصة (${addedWords.size} كلمة)",
                            color = if (addedWords.size >= 4) Color(0xFF00CC66) else Color(0xFFFF3366),
                            fontSize = 14.sp
                        )
                        if (addedWords.size < 4) {
                            Text("⚠️ أضف 4 كلمات على الأقل", color = Color(0xFFFFB300), fontSize = 12.sp)
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    if (gameMode == "custom") Text("✅", fontSize = 24.sp)
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            Button(
                onClick = onStartGame,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(16.dp, RoundedCornerShape(16.dp)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00BFFF)
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🚀", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ابدأ اللعب", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onOpenDictionary,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .shadow(8.dp, RoundedCornerShape(12.dp)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF333366)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("📚", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("إدارة الكلمات", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

// ============================================
// 🎮 لعبة الاختيار
// ============================================
@Composable
fun QuizGame(
    words: List<Word>,
    highScore: Int,
    gameMode: String,
    onBack: () -> Unit,
    onOpenDictionary: () -> Unit,
    onSaveHighScore: (Int) -> Unit
) {
    var score by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(5) }
    var gameOver by remember { mutableStateOf(false) }
    var question by remember { mutableStateOf("") }
    var options by remember { mutableStateOf(listOf<String>()) }
    var correctAnswer by remember { mutableStateOf("") }
    var selectedOption by remember { mutableStateOf("") }
    var optionColors by remember { mutableStateOf(mapOf<String, Color>()) }
    var message by remember { mutableStateOf("") }
    var messageColor by remember { mutableStateOf(Color(0xFFFFCC00)) }
    var showMessage by remember { mutableStateOf(false) }
    var roundActive by remember { mutableStateOf(true) }
    var answered by remember { mutableStateOf(false) }
    var currentLevel by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(10) }
    var timerActive by remember { mutableStateOf(false) }
    var usedQuestions by remember { mutableStateOf(mutableSetOf<String>()) }

    val levels = listOf("🟢 سهل", "🟡 متوسط", "🔴 صعب")
    val levelWords = listOf(easyWords, mediumWords, hardWords)

    val wordsList = if (gameMode == "levels") {
        levelWords[currentLevel]
    } else {
        words.filter { word ->
            !easyWords.any { it.question == word.question && it.answer == word.answer } &&
                    !mediumWords.any { it.question == word.question && it.answer == word.answer } &&
                    !hardWords.any { it.question == word.question && it.answer == word.answer }
        }
    }

    val coroutineScope = rememberCoroutineScope()

    fun startRound() {
        if (gameOver || lives <= 0 || wordsList.isEmpty()) {
            gameOver = true
            if (score > highScore) {
                onSaveHighScore(score)
            }
            return
        }

        val availableWords = wordsList.filter { !usedQuestions.contains(it.question) }
        val finalAvailableWords = if (availableWords.isEmpty()) {
            usedQuestions.clear()
            wordsList
        } else {
            availableWords
        }

        val randomWord = finalAvailableWords[Random.nextInt(finalAvailableWords.size)]
        usedQuestions.add(randomWord.question)

        question = randomWord.question
        correctAnswer = randomWord.answer

        val sameLanguageWords = wordsList.filter {
            it.language == randomWord.language && it.answer != correctAnswer
        }

        val wrongAnswers = sameLanguageWords
            .shuffled()
            .take(3)
            .map { it.answer }

        val finalWrongAnswers = if (wrongAnswers.size < 3) {
            wordsList
                .filter { it.answer != correctAnswer }
                .shuffled()
                .take(3)
                .map { it.answer }
        } else {
            wrongAnswers
        }

        val allOptions = (listOf(correctAnswer) + finalWrongAnswers).shuffled()
        options = allOptions
        optionColors = allOptions.associateWith { Color(0xFF2A2A4A) }
        selectedOption = ""
        answered = false
        roundActive = true
        showMessage = false
        message = ""

        timeLeft = 10
        timerActive = true

        coroutineScope.launch {
            while (timeLeft > 0 && timerActive && !answered && !gameOver) {
                delay(1000)
                timeLeft--
            }

            if (timeLeft == 0 && !answered && !gameOver && roundActive) {
                timerActive = false
                roundActive = false
                answered = true
                lives--
                message = "⏰ انتهى الوقت! الإجابة: $correctAnswer"
                messageColor = Color(0xFFFF6600)
                optionColors = optionColors.mapValues {
                    if (it.key == correctAnswer) Color(0xFF00CC66) else Color(0xFFFF3366)
                }
                showMessage = true

                if (lives <= 0) {
                    gameOver = true
                    if (score > highScore) {
                        onSaveHighScore(score)
                    }
                } else {
                    delay(1500)
                    if (!gameOver) startRound()
                }
            }
        }
    }

    fun handleAnswer(option: String) {
        if (answered || !roundActive || gameOver) return

        timerActive = false
        answered = true
        roundActive = false
        selectedOption = option

        val baseScore = when {
            gameMode == "custom" -> 15
            currentLevel == 0 -> 10
            currentLevel == 1 -> 20
            else -> 30
        }

        if (option == correctAnswer) {
            val bonus = timeLeft
            val totalScore = baseScore + bonus
            score += totalScore
            message = "✅ ممتاز! +$totalScore نقاط (بونس $bonus)"
            messageColor = Color(0xFF00CC66)
            optionColors = optionColors.mapValues {
                if (it.key == correctAnswer) Color(0xFF00CC66) else it.value
            }
        } else {
            lives--
            message = "❌ خطأ! الإجابة: $correctAnswer"
            messageColor = Color(0xFFFF3366)
            optionColors = optionColors.mapValues {
                when {
                    it.key == correctAnswer -> Color(0xFF00CC66)
                    it.key == option -> Color(0xFFFF3366)
                    else -> it.value
                }
            }
        }

        showMessage = true

        coroutineScope.launch {
            delay(1500)
            if (lives <= 0) {
                gameOver = true
                if (score > highScore) {
                    onSaveHighScore(score)
                }
            } else {
                startRound()
            }
        }
    }

    fun changeLevel(index: Int) {
        if (gameMode == "levels") {
            currentLevel = index
            usedQuestions.clear()
            startRound()
        }
    }

    LaunchedEffect(Unit) {
        startRound()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A0A1F), Color(0xFF1A1A3F))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("🏆 $score", color = Color(0xFF00FFCC), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("👑 $highScore", color = Color(0xFFFFB300), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    if (gameMode == "custom") {
                        Text("✏️ كلماتي", color = Color(0xFFFFB300), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("❤️".repeat(lives), color = Color(0xFFFF3366), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (gameMode == "levels") {
                            var expanded by remember { mutableStateOf(false) }
                            Box(
                                modifier = Modifier
                                    .clickable { expanded = true }
                                    .background(Color(0xFF333366), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(levels[currentLevel], color = Color.White, fontSize = 12.sp)
                                DropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false },
                                    modifier = Modifier.background(Color(0xFF1A1A3F))
                                ) {
                                    levels.forEachIndexed { index, level ->
                                        DropdownMenuItem(
                                            text = { Text(level, color = Color.White) },
                                            onClick = {
                                                changeLevel(index)
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                        }

                        if (gameMode == "custom") {
                            Button(
                                onClick = onOpenDictionary,
                                modifier = Modifier
                                    .height(32.dp)
                                    .width(65.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF333366)
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("📚 قاموس", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                        }

                        Button(
                            onClick = onBack,
                            modifier = Modifier
                                .height(32.dp)
                                .width(55.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF663366)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("رجوع", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (!gameOver && roundActive) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⏱️", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    LinearProgressIndicator(
                        progress = timeLeft / 10f,
                        modifier = Modifier.weight(1f).height(8.dp).shadow(4.dp, RoundedCornerShape(4.dp)),
                        color = when {
                            timeLeft > 7 -> Color(0xFF00CC66)
                            timeLeft > 4 -> Color(0xFFFFB300)
                            else -> Color(0xFFFF3366)
                        },
                        trackColor = Color(0xFF333366)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("$timeLeft", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (!gameOver && question.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(20.dp, RoundedCornerShape(20.dp))
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0xFF3A3A6A), Color(0xFF5A5A8A))
                            ),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(20.dp)
                ) {
                    Text(
                        text = question,
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (showMessage) {
                Text(
                    text = message,
                    color = messageColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            if (!gameOver && options.isNotEmpty()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        for (i in 0..1) {
                            if (i < options.size) {
                                val option = options[i]
                                val backgroundColor = optionColors[option] ?: Color(0xFF2A2A4A)

                                Button(
                                    onClick = { if (roundActive && !answered && !gameOver) handleAnswer(option) },
                                    modifier = Modifier.weight(1f).height(56.dp).shadow(8.dp, RoundedCornerShape(14.dp)),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = backgroundColor,
                                        disabledContainerColor = backgroundColor
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    enabled = roundActive && !answered && !gameOver
                                ) {
                                    Text(option, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        for (i in 2..3) {
                            if (i < options.size) {
                                val option = options[i]
                                val backgroundColor = optionColors[option] ?: Color(0xFF2A2A4A)

                                Button(
                                    onClick = { if (roundActive && !answered && !gameOver) handleAnswer(option) },
                                    modifier = Modifier.weight(1f).height(56.dp).shadow(8.dp, RoundedCornerShape(14.dp)),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = backgroundColor,
                                        disabledContainerColor = backgroundColor
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    enabled = roundActive && !answered && !gameOver
                                ) {
                                    Text(option, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        if (gameOver) {
            GameOverScreen(
                score = score,
                highScore = highScore,
                onRestart = {
                    score = 0
                    lives = 5
                    gameOver = false
                    showMessage = false
                    selectedOption = ""
                    optionColors = mapOf()
                    usedQuestions.clear()
                    if (gameMode == "levels") currentLevel = 0
                    startRound()
                },
                onBack = onBack
            )
        }
    }
}

// ============================================
// 📚 شاشة القاموس
// ============================================
@Composable
fun DictionaryScreen(
    words: List<Word>,
    onBack: () -> Unit,
    onEditWord: (Int) -> Unit,
    onDeleteWord: (Int) -> Unit,
    onAddWord: () -> Unit
) {
    // ✅ الكلمات المعروضة في القاموس = الكلمات الافتراضية (10) + الكلمات المضافة
    val levelWords = easyWords + mediumWords + hardWords
    val dictionaryWords = words.filter { word ->
        !levelWords.any { it.question == word.question && it.answer == word.answer }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A1F))
            .padding(16.dp)
    ) {
        Text(
            text = "📚 القاموس",
            color = Color(0xFF00FFCC),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00FFCC),
                contentColor = Color(0xFF0A0A1F)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🎮", fontSize = 16.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text("العودة للعبة", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onAddWord,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00CC66)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("➕", fontSize = 16.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text("إضافة كلمة", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // ✅ عرض عدد الكلمات
        val addedCount = dictionaryWords.size - defaultDictionaryWords.size
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("📝 ${dictionaryWords.size} كلمة (${defaultDictionaryWords.size} افتراضية + $addedCount مضافة)",
                color = Color.Gray, fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (dictionaryWords.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("📭 لا توجد كلمات!", color = Color.Gray, fontSize = 18.sp)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(dictionaryWords.indices.toList()) { index ->
                    val realIndex = words.indexOf(dictionaryWords[index])
                    WordItem(
                        word = dictionaryWords[index],
                        index = realIndex,
                        onEdit = { onEditWord(realIndex) },
                        onDelete = { onDeleteWord(realIndex) }
                    )
                }
            }
        }
    }
}

@Composable
fun WordItem(
    word: Word,
    index: Int,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1A1A3F)
        ),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = word.question,
                        color = Color(0xFF00FFCC),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "(${word.language})",
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }
                Text(
                    text = "→ ${word.answer}",
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
            Row {
                Button(
                    onClick = onEdit,
                    modifier = Modifier.size(34.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFFB300)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("✏️", fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Button(
                    onClick = onDelete,
                    modifier = Modifier.size(34.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF3366)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("🗑️", fontSize = 14.sp)
                }
            }
        }
    }
}

// ============================================
// ✏️ شاشة التحرير
// ============================================
@Composable
fun EditWordScreen(
    word: Word?,
    index: Int,
    onSave: (Word) -> Unit,
    onCancel: () -> Unit,
    context: Context
) {
    var question by remember { mutableStateOf(word?.question ?: "") }
    var answer by remember { mutableStateOf(word?.answer ?: "") }
    var selectedLanguage by remember { mutableStateOf(word?.language ?: "العربية") }
    var isTranslating by remember { mutableStateOf(false) }
    var translationError by remember { mutableStateOf(false) }

    var sourceLanguage by remember { mutableStateOf("English") }
    var targetLanguage by remember { mutableStateOf("Français") }

    val languages = listOf("English", "Français", "Español", "العربية")
    val langCodes = mapOf(
        "English" to "en",
        "Français" to "fr",
        "Español" to "es",
        "العربية" to "ar"
    )

    val wordLanguages = listOf("العربية", "Français", "English", "Español")

    fun translateText(text: String, sourceLang: String, targetLang: String) {
        if (text.isBlank()) return
        isTranslating = true
        translationError = false

        val queue = Volley.newRequestQueue(context)
        val encodedText = URLEncoder.encode(text, "UTF-8")
        val url = "https://lingva.ml/api/v1/$sourceLang/$targetLang/$encodedText"

        val request = JsonObjectRequest(
            Request.Method.GET,
            url,
            null,
            { response ->
                try {
                    val translated = response.getString("translation")
                    if (translated.isNotBlank() && translated != text) {
                        answer = translated
                        isTranslating = false
                    } else {
                        translationError = true
                        isTranslating = false
                    }
                } catch (e: Exception) {
                    translationError = true
                    isTranslating = false
                }
            },
            {
                translationError = true
                isTranslating = false
            }
        )
        queue.add(request)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0A1F))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (index == -1) "➕ إضافة كلمة" else "✏️ تعديل كلمة",
            color = Color(0xFF00FFCC),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("لغة الترجمة:", color = Color.White, fontSize = 14.sp)
            var expanded by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clickable { expanded = true }
                    .background(Color(0xFF1A1A3F), RoundedCornerShape(8.dp))
                    .padding(10.dp)
            ) {
                Text(selectedLanguage, color = Color(0xFF00FFCC), fontSize = 14.sp)
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(Color(0xFF1A1A3F))
                ) {
                    wordLanguages.forEach { lang ->
                        DropdownMenuItem(
                            text = { Text(lang, color = Color.White) },
                            onClick = {
                                selectedLanguage = lang
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("من:", color = Color.White, fontSize = 14.sp)
            var expandedSource by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clickable { expandedSource = true }
                    .background(Color(0xFF1A1A3F), RoundedCornerShape(8.dp))
                    .padding(10.dp)
            ) {
                Text(sourceLanguage, color = Color(0xFF00FFCC), fontSize = 14.sp)
                DropdownMenu(
                    expanded = expandedSource,
                    onDismissRequest = { expandedSource = false },
                    modifier = Modifier.background(Color(0xFF1A1A3F))
                ) {
                    languages.forEach { lang ->
                        DropdownMenuItem(
                            text = { Text(lang, color = Color.White) },
                            onClick = {
                                sourceLanguage = lang
                                expandedSource = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("إلى:", color = Color.White, fontSize = 14.sp)
            var expandedTarget by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clickable { expandedTarget = true }
                    .background(Color(0xFF1A1A3F), RoundedCornerShape(8.dp))
                    .padding(10.dp)
            ) {
                Text(targetLanguage, color = Color(0xFF00FFCC), fontSize = 14.sp)
                DropdownMenu(
                    expanded = expandedTarget,
                    onDismissRequest = { expandedTarget = false },
                    modifier = Modifier.background(Color(0xFF1A1A3F))
                ) {
                    languages.forEach { lang ->
                        DropdownMenuItem(
                            text = { Text(lang, color = Color.White) },
                            onClick = {
                                targetLanguage = lang
                                expandedTarget = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = question,
            onValueChange = {
                question = it
                if (it.isBlank()) answer = ""
            },
            label = { Text("الكلمة") },
            placeholder = { Text("مثال: Hello") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFF00FFCC),
                unfocusedBorderColor = Color.Gray,
                focusedLabelColor = Color(0xFF00FFCC),
                unfocusedLabelColor = Color.Gray
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                val sourceCode = langCodes[sourceLanguage] ?: "en"
                val targetCode = langCodes[targetLanguage] ?: "fr"
                translateText(question, sourceCode, targetCode)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            enabled = question.isNotBlank() && !isTranslating,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00BFFF),
                disabledContainerColor = Color(0xFF333366)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🌍", fontSize = 18.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isTranslating) "جاري الترجمة..." else "ترجمة تلقائية",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        if (translationError) {
            Text("⚠️ فشلت الترجمة. تأكد من الاتصال بالإنترنت.", color = Color(0xFFFF3366), fontSize = 13.sp)
            TextButton(onClick = {
                val sourceCode = langCodes[sourceLanguage] ?: "en"
                val targetCode = langCodes[targetLanguage] ?: "fr"
                translateText(question, sourceCode, targetCode)
            }) {
                Text("🔄 إعادة المحاولة", color = Color(0xFF00FFCC))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = answer,
            onValueChange = { answer = it },
            label = { Text("الترجمة") },
            placeholder = { Text("الترجمة") },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFF00FFCC),
                unfocusedBorderColor = Color.Gray,
                focusedLabelColor = Color(0xFF00FFCC),
                unfocusedLabelColor = Color.Gray
            )
        )

        Spacer(modifier = Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    if (question.isNotBlank() && answer.isNotBlank()) {
                        onSave(Word(question.trim(), answer.trim(), selectedLanguage))
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                enabled = question.isNotBlank() && answer.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00CC66),
                    disabledContainerColor = Color(0xFF333366)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("💾", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("حفظ", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Button(
                onClick = onCancel,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF333366)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("❌", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("إلغاء", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

// ============================================
// 🎮 شاشة Game Over
// ============================================
@Composable
fun GameOverScreen(
    score: Int,
    highScore: Int,
    onRestart: () -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC0A0A1F))
            .clickable { },
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .padding(16.dp)
                .shadow(30.dp, RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1A1A3F)
            ),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "💀 انتهت اللعبة",
                    color = Color(0xFFFF3366),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "🏆 نتيجتك: $score",
                    color = Color(0xFF00FFCC),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                if (score >= highScore && score > 0) {
                    Text(
                        text = "🎉 رقم قياسي جديد! 🎉",
                        color = Color(0xFFFFB300),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = "👑 أفضل نتيجة: $highScore",
                        color = Color(0xFFFFB300),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onRestart,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .shadow(16.dp, RoundedCornerShape(16.dp)),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00CC66)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🔄", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("العب مرة أخرى", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    Button(
                        onClick = onBack,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .shadow(16.dp, RoundedCornerShape(16.dp)),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF663366)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("⬅️", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("العودة", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewGame() {
    MaterialTheme {
        QuizGame(
            words = easyWords,
            highScore = 0,
            gameMode = "levels",
            onBack = {},
            onOpenDictionary = {},
            onSaveHighScore = {}
        )
    }
}
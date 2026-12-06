import kotlin.random.Random
import kotlinx.coroutines.*

class Owner(
    var name: String,
    val masterPasswordHash: String,
    var faceIdHash: String? = null,
    var fingerprintHash: String? = null,
    var heirContact: Owner? = null
){
    init{
        require(masterPasswordHash.length >= 4) { "The password is too short! Minimum of 4 characters" }
        println("Login Successful...")
    }
}

data class Password(
    var serviceName: String,
    private var password: String
){
    init{
        password = "AES256(${password})"
    }

    companion object {
        private val encryption = "AES256"

        fun passwordGenerator(serviceName: String): Password {
            return Password(serviceName,"${Random.nextInt()}")
        }
    }
}

class Database(password: Password, newOwner: Owner){

    init{
        println("A new data lake has been created")
    }

    var passwords = mutableListOf<Password>()

    val size: Int
        get() = passwords.size

    var owner: Owner = newOwner
        set(value) {
            println("Attention! The database owner is changing to: ${value.name}")
            field = value
        }

    constructor(serviceName: String,newOwner: Owner):this(Password.passwordGenerator(serviceName),newOwner)
}




enum class Messages(val message: String){
    NEW_OBJECT("New object"),
    NEW_OWNER("New owner");
}

sealed class Result
data class Success(val data: String) : Result()
data class Failure(val error: Throwable?) : Result()




fun messageString(message: Messages): String = when (message) {
    Messages.NEW_OBJECT-> "New object"
    Messages.NEW_OWNER -> "New owner"
}

fun boolResult(result: Result): Boolean = when (result) {
    is Failure -> false
    is Success -> true
}

suspend fun getDatabasePaswords(database: Database): MutableList<Password> {
    delay(5000);
    return database.passwords;
}

suspend fun getGoodList(passwords: MutableList<Password>): MutableList<Password> {
    delay(5000)
    val goodPass = passwords.filter{ it.serviceName != "" }.toMutableList()
    return goodPass;
}



fun main() = runBlocking {
    val p1 = Password("Googl","356432" )
    val p2 = Password("Fire","3f643g" )
    val p11 = p1
    val owner = Owner(
        name = "Oleksandr",
        masterPasswordHash = "hash_12345",
        faceIdHash = null,
        fingerprintHash = "fp_abc",
        heirContact = null
    )
    owner.name = "Oleg"
    owner.faceIdHash = "hash_14445"

    println(p1 == p11)
    println(p1)

    val p1m = p1.copy(password = "456745")
    println(p1m)

    println(messageString(Messages.NEW_OBJECT))
    println(boolResult(Success("Betmen")))

    val database = Database(p1,owner)
    database.passwords = mutableListOf(p1,p2);
    println(database.size)

    println("\n New  Practical Assignment \n")

    val myUnmutableList = listOf(
        Password("Google", "GooP@ssw0rd!2026"),
        Password("GitHub", "Git_Secure_Key#99"),
        Password("Telegram", "Tg_Chat_Secret_42"),
        Password("Netflix", "MovieFlix_2026_x"),
        Password("BankApp", "Mega_Secure_Bank#1")
    );

    val myMutableList = mutableListOf(
        Password("Steam", "Gamer_Boy_2026!"),
        Password("Discord", "VoiceChat_Pass#88"),
        Password("Notion", "Notes_Workspace_77"),
        Password("Spotify", "Music_Stream_Beats!"),
        Password("Trello", "Kanban_Board_Key_33")
    );

    myMutableList.add(p1);
    val myNewList1 = myUnmutableList + myMutableList;
    val myNewList2 = myNewList1 - myMutableList;


    val myMap = mapOf(
        p1 to "password",
        p2 to "token",
        Password("Git_Bub","ghp_aB1cDeF2GhiJ3KlMnOpQrStUvWxYz4567685") to "token"
    )
    val filterMyMap = myMap.filterValues { it == "token" };
    println(filterMyMap);
    val groupMyMap = myMap.entries.groupBy {it.value};

    println("\n==myMap==");
    for (item in groupMyMap) {
        println("\n" + item.key + " -> " + item.value);
    }
    val listOfDatabaseList = listOf(

        Database(p1,owner),
        Database(p2,owner),
        Database(Password("Steam", "Gamer_Boy_2026!"),owner),
        
        database,
        Database(p2,owner),
        Database(Password("Git_Bub", "ghp_aB1cDeF2GhiJ3KlMnOpQrStUvWxYz4567685"),owner)

    )
    myUnmutableList.size
    val databasePaswords = listOfDatabaseList.flatMap{it.passwords};
    println(databasePaswords);

    val word = myUnmutableList.asSequence().map{it.serviceName}.filter {it.length < 7}.first {it[0] == 'G'};
    //при звичайному списку обробимо myUnmutableList.size елементів <=> за нашоЇ реалізації лише 1
    println(word);


    println("\n\n>>Suspend fun")
    println("5sec");
    val dPass = getDatabasePaswords(database);
    println(dPass)
    println("5sec");
    val goodPass = getGoodList(dPass);
    println(goodPass);
    println("5 + 5 = 10sec");

    println("\nWith launch = only 5sec")
    launch{
        val dPass = getDatabasePaswords(database);
        println(dPass)
    }
    launch{
        val goodPass = getGoodList(dPass);
        println(goodPass);
    }
    println("Start!");

}

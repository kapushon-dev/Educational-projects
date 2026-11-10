import kotlin.random.Random

class Owner(
    var name: String,
    val masterPasswordHash: String,
    var faceIdHash: String? = null,
    var fingerprintHash: String? = null,
    var heirContact: Owner? = null
){
    init{
        require(masterPasswordHash.length >= 4) { "The password is too short! Minimum of 4 characters" }
        println("Login Successful...");
    }
}

data class Password(
    var serviceName: String,
    private var password: String
){
    init{
        password = "AES256(${password})";
    }

    companion object {
        private val encryption = "AES256";

        fun passwordGenerator(serviceName: String): Password {
            return Password(serviceName,"${Random.nextInt()}");
        }
    }
}



class Database(password: Password, newOwner: Owner){

    init{
        println("A new data lake has been created");
    }

    var passwords = mutableListOf<Password>();

    val size: Int
        get() = passwords.size;

    var owner: Owner = newOwner
        set(value) {
            println("Attention! The database owner is changing to: ${value.name}");
            field = value;
        }

    constructor(serviceName: String,newOwner: Owner):this(Password.passwordGenerator(serviceName),newOwner){
    }
}

enum class Messages(val message: String){
    NEW_OBJECT("New object"),
    NEW_OWNER("New owner");
}

sealed class Result;
data class Success(val data: String) : Result();
data class Failure(val error: Throwable?) : Result();

fun messageString(message: Messages): String = when (message) {
    Messages.NEW_OBJECT-> "New object";
    Messages.NEW_OWNER -> "New owner";
}

fun boolResult(result: Result): Boolean = when (result) {
    is Failure -> false;
    is Success -> true;
}

fun main() {
    val p1 = Password("Googl","356432" );
    val p2 = Password("Fire","3f643g" );
    val p11 = p1;
    val owner = Owner(
        name = "Oleksandr",
        masterPasswordHash = "hash_12345",
        faceIdHash = null,
        fingerprintHash = "fp_abc",
        heirContact = null
    );
    owner.name = "Oleg";
    owner.faceIdHash = "hash_14445";

    println(p1 == p11);
    println(p1);

    val p1m = p1.copy(password = "456745");
    println(p1m);

    println(messageString(Messages.NEW_OBJECT));
    println(boolResult(Success("Betmen")));

    val database = Database(p1,owner);
    println(database.size);

    println("\n New  Practical Assignment \n");





}
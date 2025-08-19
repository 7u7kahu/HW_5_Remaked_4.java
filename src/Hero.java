public class Hero {
    private int health;
    private int damage;
    private String superAbility;

    // Конструктор с 3 параметрами
    public Hero(int health, int damage, String superAbility) {
        this.health = health;
        this.damage = damage;
        this.superAbility = superAbility;
    }

    // Конструктор только с двумя параметрами
    public Hero(int health, int damage) {
        this.health = health;
        this.damage = damage;
        this.superAbility = "Нет способности";
    }

    public int getHealth() {
        return health;
    }

    public int getDamage() {
        return damage;
    }

    public String getSuperAbility() {
        return superAbility;
    }

    public void setHealth(int health) {
        this.health = Math.max(health, 0); // чтобы не было отрицательных
    }
}

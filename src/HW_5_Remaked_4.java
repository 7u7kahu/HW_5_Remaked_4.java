import java.util.Random;

public class HW_5_Remaked_4 {
    private static int roundNumber;
    private static Boss boss = new Boss();
    private static Hero[] heroes;
    private static Random random = new Random();

    private static boolean witcherUsed = false;
    private static boolean bossStunned = false;

    public static void main(String[] args) {
        // Настраиваем босса
        boss.setHealth(1800);
        boss.setDamage(80);

        // Создаём героев
        heroes = createHeroes();

        printStatistics();
        while (!isGameOver()) {
            playRound();
        }
    }

    private static Hero[] createHeroes() {
        return new Hero[]{
                new Hero(280, 20, "Physical"),
                new Hero(270, 15, "Magical"),
                new Hero(250, 10, "Kinetic"),
                new Hero(280, 0, "Medic"),
                new Hero(500, 5, "Golem"),
                new Hero(250, 15, "Lucky"),
                new Hero(220, 0, "Witcher"),
                new Hero(280, 25, "Thor")
        };
    }

    private static void playRound() {
        roundNumber++;
        chooseBossDefence();

        if (!bossStunned) {
            bossAttack();
        } else {
            System.out.println("⚡ Boss stunned and skips this round!");
            bossStunned = false;
        }

        medicHeal();
        heroesAttack();
        witcherRevive();
        printStatistics();
    }

    private static void chooseBossDefence() {
        int randomIndex = random.nextInt(heroes.length);
        boss.setDefenceType(heroes[randomIndex].getSuperAbility());
    }

    private static void heroesAttack() {
        for (Hero hero : heroes) {
            if (hero.getHealth() > 0 && boss.getHealth() > 0 && hero.getDamage() > 0) {
                int damage = hero.getDamage();

                // крит урон (если защита НЕ совпадает)
                if (boss.getDefenceType() != null && !boss.getDefenceType().equals(hero.getSuperAbility())) {
                    int coef = random.nextInt(9) + 2; // множитель 2..10
                    damage *= coef;
                    System.out.println(hero.getSuperAbility() + " did CRITICAL damage: " + damage);
                }

                boss.setHealth(boss.getHealth() - damage);

                // Thor шанс 50% оглушить босса
                if (hero.getSuperAbility().equals("Thor") && boss.getHealth() > 0 && random.nextBoolean()) {
                    bossStunned = true;
                    System.out.println("⚡ Thor stunned the Boss!");
                }
            }
        }
    }

    private static void bossAttack() {
        int golemIndex = 4;
        int absorbedPerHero = boss.getDamage() / 5;
        int totalAbsorbed = 0;

        for (int i = 0; i < heroes.length; i++) {
            if (heroes[i].getHealth() > 0 && i != golemIndex) {
                if (!luckyDodge(i)) {
                    int damageToHero = boss.getDamage();
                    if (heroes[golemIndex].getHealth() > 0) {
                        damageToHero -= absorbedPerHero;
                    }
                    heroes[i].setHealth(heroes[i].getHealth() - damageToHero);
                    if (heroes[golemIndex].getHealth() > 0) {
                        totalAbsorbed += absorbedPerHero;
                    }
                }
            }
        }

        if (heroes[golemIndex].getHealth() > 0) {
            heroes[golemIndex].setHealth(heroes[golemIndex].getHealth() - totalAbsorbed);
            System.out.println("Golem absorbed total damage: " + totalAbsorbed);
        }
    }

    private static boolean luckyDodge(int heroIndex) {
        if (heroes[heroIndex].getSuperAbility().equals("Lucky")) {
            if (random.nextInt(100) < 25) {
                System.out.println("Lucky dodged the attack!");
                return true;
            }
        }
        return false;
    }

    private static void medicHeal() {
        int healAmount = 40;
        for (int i = 0; i < heroes.length; i++) {
            if (heroes[i].getSuperAbility().equals("Medic") && heroes[i].getHealth() > 0) {
                for (int j = 0; j < heroes.length; j++) {
                    if (j != i && heroes[j].getHealth() > 0 && heroes[j].getHealth() < 100) {
                        heroes[j].setHealth(heroes[j].getHealth() + healAmount);
                        System.out.println("Medic healed " + heroes[j].getSuperAbility() + " for " + healAmount);
                        return;
                    }
                }
            }
        }
    }

    private static void witcherRevive() {
        int witcherIndex = -1;
        for (int i = 0; i < heroes.length; i++) {
            if (heroes[i].getSuperAbility().equals("Witcher")) {
                witcherIndex = i;
                break;
            }
        }

        if (witcherIndex != -1 && !witcherUsed && heroes[witcherIndex].getHealth() > 0) {
            for (int i = 0; i < heroes.length; i++) {
                if (heroes[i].getHealth() <= 0 && i != witcherIndex) {
                    heroes[i].setHealth(heroes[witcherIndex].getHealth());
                    heroes[witcherIndex].setHealth(0);
                    witcherUsed = true;
                    System.out.println("⚰ Witcher revived " + heroes[i].getSuperAbility() + "!");
                    break;
                }
            }
        }
    }

    private static boolean isGameOver() {
        if (boss.getHealth() <= 0) {
            System.out.println("Heroes won!");
            return true;
        }

        boolean allDead = true;
        for (Hero hero : heroes) {
            if (hero.getHealth() > 0) {
                allDead = false;
                break;
            }
        }
        if (allDead) {
            System.out.println("Boss won!");
            return true;
        }
        return false;
    }

    private static void printStatistics() {
        System.out.println("ROUND " + roundNumber + " -----------");
        System.out.println("Boss health: " + boss.getHealth() + " damage: " + boss.getDamage()
                + " defence: " + (boss.getDefenceType() == null ? "none" : boss.getDefenceType()));
        for (Hero hero : heroes) {
            System.out.println(hero.getSuperAbility()
                    + " health: " + hero.getHealth()
                    + " damage: " + hero.getDamage());
        }
    }
}

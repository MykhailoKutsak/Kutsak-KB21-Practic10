import java.util.Scanner;

public class AuthenticationSystem {

    static final int MAX_USERS = 15;
    static String[] usernames = new String[MAX_USERS];
    static String[] passwords = new String[MAX_USERS];
    static int userCount = 0;

    static String[] forbiddenPasswords = new String[10];
    static int forbiddenCount = 0;

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        while (true) {
            try {
                System.out.println("\n1 - Додати користувача");
                System.out.println("2 - Видалити користувача");
                System.out.println("3 - Аунтетифікація користувача");
                System.out.println("4 - Додати заборонений пароль");
                System.out.println("0 - Вихід");

                int choice = scanner.nextInt();
                scanner.nextLine();

                switch (choice) {
                    case 1:
                        addUser(scanner);
                        break;
                    case 2:
                        deleteUser(scanner);
                        break;
                    case 3:
                        authenticate(scanner);
                        break;
                    case 4:
                        addForbiddenPassword(scanner);
                        break;
                    case 0:
                        return;
                    default:
                        System.out.println("Хибний вибір");
                }

            } catch (UserLimitException | InvalidUsernameException |
                     InvalidPasswordException | UserNotFoundException |
                     AuthenticationException e) {

                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }

    static void addUser(Scanner scanner)
            throws UserLimitException, InvalidUsernameException, InvalidPasswordException {

        if (userCount >= MAX_USERS)
            throw new UserLimitException("Вже заповнена максимальна кількість користувачів");

        System.out.print("Введіть ім'я: ");
        String username = scanner.nextLine();
        validateUsername(username);

        System.out.print("Введіть пароль: ");
        String password = scanner.nextLine();
        validatePassword(password);

        for (int i = 0; i < MAX_USERS; i++) {
            if (usernames[i] == null) {
                usernames[i] = username;
                passwords[i] = password;
                userCount++;
                System.out.println("Користувача додано");
                return;
            }
        }
    }

    static void deleteUser(Scanner scanner) throws UserNotFoundException {

        System.out.print("Введіть ім'я користувача для видалення ");
        String username = scanner.nextLine();

        for (int i = 0; i < MAX_USERS; i++) {
            if (username.equals(usernames[i])) {
                usernames[i] = null;
                passwords[i] = null;
                userCount--;
                System.out.println("Користувача видалено");
                return;
            }
        }

        throw new UserNotFoundException("Користувача не знайдено");
    }

    static void authenticate(Scanner scanner)
            throws AuthenticationException {

        System.out.print("Введіть ім'я");
        String username = scanner.nextLine();

        System.out.print("Введіть пароль: ");
        String password = scanner.nextLine();

        for (int i = 0; i < MAX_USERS; i++) {
            if (username.equals(usernames[i])) {
                if (password.equals(passwords[i])) {
                    System.out.println("Користувача аунтетифіковано");
                    return;
                } else {
                    throw new AuthenticationException("Хибний пароль");
                }
            }
        }

        throw new AuthenticationException("Користувача не знайдено");
    }

    static void addForbiddenPassword(Scanner scanner) {

        if (forbiddenCount >= forbiddenPasswords.length) {
            System.out.println("Список заборон заповнено");
            return;
        }

        System.out.print("Введіть заборонене слово: ");
        forbiddenPasswords[forbiddenCount++] = scanner.nextLine();
        System.out.println("Заборонене слово додано");
    }

    static void validateUsername(String username)
            throws InvalidUsernameException {

        if (username.length() < 5)
            throw new InvalidUsernameException("Довжина імені мінімум 5 символів");

        for (int i = 0; i < username.length(); i++) {
            if (username.charAt(i) == ' ')
                throw new InvalidUsernameException("Ім'я користувача не може містити пробіли");
        }
    }

    static void validatePassword(String password)
            throws InvalidPasswordException {

        if (password.length() < 10)
            throw new InvalidPasswordException("Довжина паролю мінімум 10 символів");

        int digitCount = 0;
        boolean hasSpecial = false;

        String forbidden[] = {"admin", "pass", "password", "qwerty", "ytrewq"};

        for (int i = 0; i < forbidden.length; i++) {
            if (password.contains(forbidden[i]))
                throw new InvalidPasswordException("Пароль містить заборонене слово");
        }

        for (int i = 0; i < forbiddenCount; i++) {
            if (password.contains(forbiddenPasswords[i]))
                throw new InvalidPasswordException("Слово, яке містить пароль, було додано до списку заборон");
        }

        for (int i = 0; i < password.length(); i++) {

            char ch = password.charAt(i);

            if (ch == ' ')
                throw new InvalidPasswordException("Пароль не може містити пробіли");

            if (Character.isDigit(ch))
                digitCount++;

            else if (!Character.isLetter(ch))
                hasSpecial = true;
        }

        if (digitCount < 3)
            throw new InvalidPasswordException("Пароль має містити мінімум 3 цифри");

        if (!hasSpecial)
            throw new InvalidPasswordException("Пароль має містити бодай 1 спецсимвол");
    }
}
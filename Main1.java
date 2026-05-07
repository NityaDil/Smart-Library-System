/* 
TEST CASE 1
Enter today's date: 01/04/2026

MAIN MENU
2
Enter Librarian ID: S1

1
Type: 1
Title: Data Structures
Author: Mark Allen
ISBN: I10

1
Type: 2
Title: Weekly Science
Author: John
ISBN: I11

2

5
Member ID: M1
Book ID: B6

0

MAIN MENU
1
Enter Member ID: M1

1
Enter Book ID: B1

1
Enter Book ID: B7

3

2
Enter Book ID to return: B1

0

0

*/

/*
Enter today's date (dd/mm/yyyy): 20/04/2026

MAIN MENU
2
S1

1
1
Java Basics
James
I10

1
2
Weekly Magazine
Editor
I11

5
M1
B6

5
M1
B6

5
M1
B7

0

1
M1

1
B7

1
B2

1
B3

1
B4

1
B1

1
B5

3

2
B6

0

0
*/


import java.util.Scanner;
class BookUnavailableException extends Exception {
    BookUnavailableException(String msg) { super(msg); }
}

class LimitExceededException extends Exception {
    LimitExceededException(String msg) { super(msg); }
}

interface Borrowable {
    void borrow(Member m) throws BookUnavailableException, LimitExceededException;
    void returnBook();}

interface Manageable {
    void addBook(Book b);
    double calcFine(Book b);}

abstract class LibraryItem {

    static int total = 0;
    String id, title, author;
    LibraryItem(String title, String author) {         
        this.id     = "B" + (++total);
        this.title  = title;
        this.author = author;}
    LibraryItem(String title, String author, String id) { 
        ++total;
        this.id     = id;
        this.title  = title;
        this.author = author;}
    abstract void show();
    abstract boolean isAvailable();
}

class Book extends LibraryItem implements Borrowable {
    static final int    DAYS = 30;
    static final double RATE = 2.0;
    String  isbn;
    boolean avail     = true;
    String  borrower  = "";
    String  dateTaken = "";
    Book(String title, String author, String isbn) {
        super(title, author);    
        this.isbn = isbn;}
    public void borrow(Member m) throws BookUnavailableException, LimitExceededException {
        if (!avail)        throw new BookUnavailableException(title + " is already borrowed.");
        if (m.normal >= 5) throw new LimitExceededException("Max 5 normal books reached.");
        avail     = false;
        borrower  = m.name;
        dateTaken = Main.todayStr;
        m.normal++;}
    public void returnBook() {
        avail     = true;
        borrower  = "";
        dateTaken = "";}
    public void show() {
        String status = avail ? "Available" : "Borrowed by " + borrower + " on " + dateTaken;
        System.out.println("Book:  [Normal] " + id + " " + title);
        System.out.println("author: "+author);
        System.out.println("Status: "+status);
        }
    public boolean isAvailable() { return avail; }
}


class WeeklyBook extends Book {
    static final int    DAYS_W = 7;
    static final double RATE_W = 5.0;
    WeeklyBook(String title, String author, String isbn) {
        super(title, author, isbn);   }

    public void borrow(Member m) throws BookUnavailableException, LimitExceededException {
        if (!avail)         throw new BookUnavailableException(title + " is already borrowed.");
        if (m.weekly >= 3)  throw new LimitExceededException("Max 3 weekly books reached.");
        avail     = false;
        borrower  = m.name;
        dateTaken = Main.todayStr;
        m.weekly++;
    }

    public void show() {
        String status = avail ? "Available" : "Borrowed by " + borrower + " on " + dateTaken;
        System.out.println("Book: [Weekly] " + id + " " + title );
        System.out.println("Author: "+author);
        System.out.println("Status: "+status);}}

//MEMBER
class Member {

    static int count = 0;
    String id, name;
    int    normal = 0, weekly = 0;
    Book[] held      = new Book[8];
    int    heldCount = 0;
    Member(String name) {
        this.id   = "M" + (++count);
        this.name = name;}
        
    void add(Book b) {
        held[heldCount++] = b;}
    Book findHeld(String bid) {
        for (int i = 0; i < heldCount; i++)
            if (held[i].id.equals(bid)) return held[i];
        return null;
    }

    void remove(Book b) {
        for (int i = 0; i < heldCount; i++) {
            if (held[i] == b) {
                held[i] = held[--heldCount];
                held[heldCount] = null;
                break;}
        }}
    void showHeld() {
        if (heldCount == 0) { System.out.println("  Nothing borrowed."); return; }
        for (int i = 0; i < heldCount; i++) held[i].show();}

    void borrowMany(Book... books) {
        for (Book b : books) {
            try {
                b.borrow(this);
                add(b);
                System.out.println("  Got: " + b.title);
            } catch (BookUnavailableException | LimitExceededException e) {
                System.out.println("  " + e.getMessage());
            }}}
}

//LIBRARIAN
class Librarian extends Member implements Manageable {

    String staffId;

    Librarian(String name,String id) {
        super(name);           
        staffId =id;
    }
    public void addBook(Book b) {
        System.out.println("  Added: " + b.title + " [" + b.id + "]");
    }

//instance of checks if book is weekly or normal book to calculate due
    public double calcFine(Book b) {
        int    allowed = (b instanceof WeeklyBook) ? WeeklyBook.DAYS_W : Book.DAYS;
        double rate    = (b instanceof WeeklyBook) ? WeeklyBook.RATE_W  : Book.RATE;
        int    overdue = Main.daysBetween(b.dateTaken, Main.todayStr) - allowed;
        return overdue > 0 ? overdue * rate : 0;}
}
//MAIN
public class Main {
    static Scanner sc = new Scanner(System.in);
    static Book[]    shelf   = new Book[50];
    static Member[]  members = new Member[20];
    static int       bCount  = 0;
    static int       mCount  = 0;
    static Librarian lib;
    static String    todayStr = "";

    public static void main(String[] args) {

        System.out.println("=== LIBRARY MANAGEMENT SYSTEM ===");

        System.out.print("Enter today's date (dd/mm/yyyy): ");
        todayStr = sc.next();
        sc.nextLine();

        // Pre-load books and members so the library is not empty at start
        shelf[bCount++] = new Book("The Alchemist", "Paulo Coelho", "I01");
        shelf[bCount++] = new Book("Atomic Habits",  "Clear",  "I02");
        shelf[bCount++] = new Book("Clean Code",     "Martin", "I03");
        shelf[bCount++] = new WeeklyBook("Tech Weekly", "Various", "I04");
        shelf[bCount++] = new WeeklyBook("News Digest", "Various", "I05");
        members[mCount++] = new Member("Alice");
        members[mCount++] = new Member("Bob");
        lib = new Librarian("Ms.Priya","S1");
        Book b =shelf[0];
        
        b.borrow(members[0])
        System.out.println("Books: " + LibraryItem.total + "  Members: " + Member.count);

        int ch;
        do {
            System.out.println("\nMAIN MENU");
            System.out.println("1. Member Login");
            System.out.println("2. Librarian Login");
            System.out.println("0. Exit");
            System.out.print("Choice: ");
            ch = sc.nextInt();
            sc.nextLine();

            if      (ch == 1) memberMenu();
            else if (ch == 2) librarianMenu();

        } while (ch != 0);
        System.out.println("Goodbye!");
    }

//Member
    static void memberMenu() {

        System.out.print("Member ID (e.g. M1): ");
        String id = sc.nextLine().trim();

        Member m = null;
        for (int i = 0; i < mCount; i++)
            if (members[i].id.equals(id)) { m = members[i]; break; }

        if (m == null)              { System.out.println("Member not found."); return; }
        if (m instanceof Librarian) { System.out.println("Use librarian login."); return; }

        System.out.println("Welcome, " + m.name + "!");

        int ch;
        do {
            System.out.println("\nMEMBER MENU");
            System.out.println("1. Borrow Book");
            System.out.println("2. Return Book");
            System.out.println("3. My Borrowed Books");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            ch = sc.nextInt();
            sc.nextLine();

            if (ch == 1) {
                System.out.println("Available books:");
                for (int i = 0; i < bCount; i++)
                    if (shelf[i].isAvailable()) shelf[i].show();

                System.out.print("Enter Book ID: ");
                String bid = sc.nextLine().trim();

                Book b = null;
                for (int i = 0; i < bCount; i++)
                    if (shelf[i].id.equals(bid)) { b = shelf[i]; break; }

                if (b == null) { System.out.println("Book not found."); }
                else {
                    try {
                        b.borrow(m);
                        m.add(b);
                        System.out.println("Borrowed successfully!");
                    } catch (BookUnavailableException | LimitExceededException e) {
                        System.out.println("Error: " + e.getMessage());
                    }}

            } else if (ch == 2) {

                m.showHeld();
                if (m.heldCount == 0) continue;

                System.out.print("Enter Book ID to return: ");
                Book b = m.findHeld(sc.nextLine().trim());

                if (b == null) { System.out.println("You have not borrowed that book."); }
                else {
                    double fine = lib.calcFine(b);
                    if (fine > 0) {
                        int allowed = (b instanceof WeeklyBook) ? WeeklyBook.DAYS_W : Book.DAYS;
                        int overdue = daysBetween(b.dateTaken, todayStr) - allowed;
                        System.out.println("Fine due: Rs." + fine + " (overdue by " + overdue + " days)");
                    }
                     else   System.out.println("No fine. Returned on time.");
                    if (b instanceof WeeklyBook) m.weekly--; else m.normal--;
                    b.returnBook();
                    m.remove(b);
                    System.out.println("Returned: " + b.title);
                }

            } else if (ch == 3)  m.showHeld();
        } while (ch != 0);}

    static void librarianMenu() {
        System.out.print("Librarian ID (e.g. SM1): ");
        String id = sc.nextLine().trim();
        if (!id.equals(lib.staffId)) { System.out.println("Librarian not found."); return; }
        System.out.println("Welcome, " + lib.name + "!");

        int ch;
        do {
            System.out.println("\nLIBRARIAN MENU");
            System.out.println("1. Add Book");
            System.out.println("2. View All Books");
            System.out.println("3. Remove Outdated Book");
            System.out.println("4. View All Members");
            System.out.println("5. Issue Book to a Member");
            System.out.println("0. Back");
            System.out.print("Choice: ");
            ch = sc.nextInt();
            sc.nextLine();

            if (ch == 1) {
                try {
                    System.out.print("Type (1=Normal, 2=Weekly): ");
                    int type = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Title  : "); String title  = sc.nextLine().trim();
                    System.out.print("Author : "); String author = sc.nextLine().trim();
                    System.out.print("ISBN   : "); String isbn   = sc.nextLine().trim();
                    if (title.isEmpty() || author.isEmpty() || isbn.isEmpty())
                        throw new IllegalArgumentException("Fields cannot be empty.");

                    Book b = (type == 2) ? new WeeklyBook(title, author, isbn) : new Book(title, author, isbn);
                    shelf[bCount++] = b;
                    lib.addBook(b);

                } catch (IllegalArgumentException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            } else if (ch == 2) {
                for (int i = 0; i < bCount; i++) shelf[i].show();

            } else if (ch == 3) {
                for (int i = 0; i < bCount; i++) shelf[i].show();
                System.out.print("Enter Book ID to remove: ");
                String bid = sc.nextLine().trim();

                boolean found = false;
                for (int i = 0; i < bCount; i++) {
                    if (shelf[i].id.equals(bid)) {
                        System.out.println("Removed: " + shelf[i].title);
                        shelf[i] = shelf[--bCount];
                        shelf[bCount] = null;
                        System.gc();
                        found = true;
                        break;
                    }
                }
                if (!found) System.out.println("Book not found.");

            } else if (ch == 4) {
                for (int i = 0; i < mCount; i++)
                    System.out.println(members[i].id + " " + members[i].name);
            } else if (ch == 5) {
                System.out.print("Member ID: ");
                String mid = sc.nextLine().trim();
                Member m = null;
                for (int i = 0; i < mCount; i++)
                    if (members[i].id.equals(mid)) { m = members[i]; break; }

                if (m == null) { System.out.println("Member not found."); continue; }
                System.out.println("Available books:");
                for (int i = 0; i < bCount; i++)
                    if (shelf[i].isAvailable()) shelf[i].show();

                System.out.print("Book ID: ");
                String bid = sc.nextLine().trim();

                Book b = null;
                for (int i = 0; i < bCount; i++)
                    if (shelf[i].id.equals(bid)) { b = shelf[i]; break; }

                if (b == null) { System.out.println("Book not found."); }
                else {
                    try {
                        b.borrow(m);
                        m.add(b);
                        System.out.println("Issued to " + m.name);
                    } catch (BookUnavailableException | LimitExceededException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                }}
        } while (ch != 0);}

    static int toDays(String date) {
        String[] p = date.split("/");
        int d = Integer.parseInt(p[0]);
        int m = Integer.parseInt(p[1]);
        int y = Integer.parseInt(p[2]);
        return y * 365 + m * 30 + d;}

     static int daysBetween(String from, String to) {
        return toDays(to) - toDays(from);
    }
}
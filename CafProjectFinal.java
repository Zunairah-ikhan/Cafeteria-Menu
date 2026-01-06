import java.util.Scanner;
import java.io.*;
import java.util.InputMismatchException;
class foodNode {
    String name;
    String origin;
    String allergen;
    int calories;
    double price;
    foodNode link;

    public foodNode(){
        name="None";
        origin="None";
        allergen="None";
        calories=0;
        price=0;
    }
    public foodNode(String name, String origin, String allergen, int calories, double price){
        this.name=name;
        this.origin=origin;
        this.allergen=allergen;
        this.calories=calories;
        this.price=price;
    }
    public foodNode(String name, String origin){
        /*
        This constructor should be used when users create new requests.
        In the main method, another foodList will be created to contain user requests.
        Each request should be created using this constructor,
        so they will only have name and country in its data,
        until admin adds it and sets other properties (allergens, calories, price).
         */
        this.name=name;
        this.origin=origin;
    }
}

class foodList {
    public String menuFile = "Menu.txt";
    public String requestFile = "Request.txt";
    public String complaintFile = "Complaint.txt";
    public foodNode front; //head, public to be accessed by other classes (Admin, User)

    //method that adds a node to the end of the list
    public foodNode addTail(String name, String origin, String allergen, int calories, double price){
        foodNode newNode = new foodNode(name, origin, allergen, calories, price);   //creating a new node to add to the list
        foodNode cur = front;

        if (front == null){
            front = newNode;        //if we want to add a node but there is no existing head, we create a head
            addMenuFile(newNode);
            return newNode;
        }

        while (cur.link != null){   //until we reach the end of the list keep traversing through it
            cur = cur.link;         //move the pointer "current" forward
        }
        cur.link = newNode;         //we link the last node to the new node we created
        addMenuFile(newNode);
        return newNode;
    }

    //method that adds a user request into the request file
    public foodNode addTail(String name, String origin){
        foodNode newNode = new foodNode(name, origin);
        foodNode cur = front;

        if (front == null){
            front = newNode;
            addReqFile(newNode);
            return newNode;
        }

        while (cur.link != null){
            cur = cur.link;
        }
        cur.link = newNode;

        addReqFile(newNode);
        return newNode;
    }

    //method that deletes the node at a specified position
    public foodNode deleteAtPosition(int position){

        if ((front == null) || (position < 1) || (position > this.length())){
            return null;}

        if (position==1){
            front = front.link;
            return front;
        }

        foodNode cur = front;   //making pointers for traversing through the list
        foodNode pre = front;
        int count=1;            //declaring and initializing a counter

        while (count < position){   //until node at position is reached..
            pre=cur;
            cur=cur.link;
            count++;                //keep traversing through list
        }

        pre.link = cur.link;    //skipping current and linking previous ot the node after current
        cur.link = null;        //detaching node at position from the linked list
        deleteFoodFile(menuFile, position);
        return cur;
    }
    public foodNode reqDeleteAtPosition(int position){
        if ((front == null) || (position < 1) || (position > this.length())){
            return null;}

        if (position==1){
            front = front.link;
            deleteFoodFile(requestFile, position);
            return front;
        }

        foodNode cur = front;   //making pointers for traversing through the list
        foodNode pre = front;
        int count=1;            //declaring and initializing a counter

        while (count < position){   //until node at position is reached..
            pre=cur;
            cur=cur.link;
            count++;                //keep traversing through list
        }

        pre.link = cur.link;    //skipping current and linking previous ot the node after current
        cur.link = null;        //detaching node at position from the linked list
        deleteFoodFile(requestFile, position);
        return cur;
    }
    public int length(){
        foodNode cur = front;
        int count = 0;

        if (cur == null)
            return 0;
        while (cur != null){
            count++;
            cur = cur.link;
        }
        return count;
    }

    public void checkAvailability(String name){
        foodNode cur = front;
        boolean found = false;

        while (cur != null){
            if (cur.name.equalsIgnoreCase(name)){
                found = true;
                System.out.println(cur.name+ " is currently on the menu!");
                display(cur);
                return;  //once the item is found, stop traversing the list
            }
            cur = cur.link;
        }
        if (!found){
            System.out.println(name+ " is not currently on the menu.");
        }
    }

    public void display(foodNode food){
        System.out.println(food.name+ "\nOrigin: " +food.origin+ "\nAllergen: " +food.allergen+
                "\nCalories: " +food.calories+ "\nPrice: $" +food.price);
    }

    //method that displays all the menu items' names in a numbered list
    public void displayItems(){
        foodNode cur = front;       //creating a pointer for traversing through the list
        int i=1;                    //the list numbering should start from 1

        if (front == null)
            System.out.println("No items on the menu yet");

        while (cur.link != null){   //keep traversing until the pointer "cur" points to null
            System.out.println(i+ ". " +cur.name);      //making the list numbered
            cur=cur.link;
            i++;
        }
        System.out.println(i+ ". " +cur.name);  //to display the very last foodNode name
    }

    //method that displays a report of all the countries of origin
    public void displayOrigins() {
        //creating an array to store the UNIQUE country names
        String[] countries = new String[this.length()];
        //creating an array to store how many times each country appears
        int[] count = new int[this.length()];

        int index = 0;  //to determine where to input new unique countries in coutries array

        foodNode cur = front;

        while (cur != null) {   //traverse through the list
            String curCountry = cur.origin;

            //checking if the country name already exists in the countries array
            boolean found = false;
            for (int i = 0; i < index; i++) {
                if (countries[i].equalsIgnoreCase(curCountry)) {
                    //if a match is found, stop searching through the array
                    found = true;
                    break;
                }
            }

            //if no match is found, add that country to the countries array
            if (!found) {
                //count the country's occurances in the menu
                int countryCount = 1;
                foodNode temp = cur.link;

                //traverse through the list in an inner loop to compare the countries of origin
                while (temp != null) {
                    if (temp.origin.equalsIgnoreCase(curCountry)) {
                        countryCount++;
                    }
                    temp = temp.link;
                }

                //store the unique country name in the countries array
                countries[index] = curCountry;
                //store the unique country's count in the count array
                count[index] = countryCount;
                index++;
            }
            cur = cur.link;
        }

        //display the countries and their counts
        for (int i = 0; i < index; i++) {
            System.out.println(countries[i] + ": " + count[i]);
        }

        if (index == 0) {
            System.out.println("No items found.");
        }
    }
    public void displayAllInfo(){
        foodNode cur = front;       //creating a pointer for traversing through the list
        int i=1;                    //list numbering starts from 1

        if (front == null)
            System.out.println("No items on the menu yet");

        while (cur.link != null){   //keep traversing until the pointer "cur" points to null
            System.out.print(i+ ". ");
            display(cur);
            System.out.println();
            cur=cur.link;
            i++;
        }
        System.out.print(i+ ". ");
        display(cur);
        System.out.println();
    }

    public void displayRequests(){
        foodNode cur = front;
        int count = 1;

        if (cur == null){
            System.out.println("No requests available.");
        }

        //traverse through the list until the last node is reached
        else{
            while (cur.link != null){
                System.out.println( count+ ". Name: " +cur.name+ ", Origin: " +cur.origin); //displaying request info in a numbered list
                cur = cur.link;
                count++;
            }
            System.out.println( count+ ". Name: " +cur.name+ ", Origin: " +cur.origin);//displays last node
        }
    }
    //////////////////////////////// methods related to files ///////////////////////////
    public void addMenuFile(foodNode food){//enters a log for each food item on the menu
        try {
            FileWriter fw = new FileWriter(menuFile, true);
            //append true will write to the end of the file rather than beginning
            BufferedWriter bw = new BufferedWriter(fw);
            bw.write(food.name+". Origin: "+food.origin+", Allergens: "+food.allergen+
                    ", Calories: "+food.calories+" kcal, Price: "+food.price+" SAR.");
            bw.newLine();
            bw.close();
        }
        catch(FileNotFoundException e){
            System.out.println("File could not be found.");
        }
        catch(IOException e) {
            System.out.println("File error.");
        }
    }

    public void addReqFile(foodNode food){//enters a log for each requested item
        try{
            FileWriter fw = new FileWriter(requestFile, true);
            //append true will write to the end of the file rather than beginning
            BufferedWriter bw = new BufferedWriter(fw);
            bw.write(food.name+". Origin: "+food.origin+".");

            bw.newLine();
            bw.close();
        }
        catch(FileNotFoundException e){
            System.out.println("File could not be found.");
        }
        catch(IOException e){
            System.out.println("File error.");
        }
    }

    public void deleteFoodFile(String originalFile, int ln){    //Deletes food from file depending on line position
        String tempFile = "temp.txt";   //create temporary text file
        File oldfile = new File(originalFile);  //create file of original file
        File newFile = new File(tempFile);      //create new file for temp.txt
        try{
            FileReader readOriginal = new FileReader(originalFile); //reads original file
            BufferedReader read = new BufferedReader(readOriginal);

            FileWriter fw = new FileWriter(tempFile);   //writes to temp file
            BufferedWriter write = new BufferedWriter(fw);
            PrintWriter writeTemp = new PrintWriter(write);

            int counter=0;  //counts each line from original file
            String line;    //stores text

            while ((line = read.readLine())!=null){
                counter++;
                if (ln != counter){             //excluding the line that equals the unwanted position,
                    writeTemp.println(line);    //this loop writes down all lines in the original txt file into the new file.
                }
            }

            writeTemp.close();  //close objects
            read.close();
            write.close();

            oldfile.delete();       //delete the original file.
            File newmenu = new File(originalFile); //creates file object with content of original file
            newFile.renameTo(newmenu);  //temporary file is renamed to the original files name, and overwrites it

        } catch(FileNotFoundException e){
            System.out.print("File not found.");
        }
        catch(IOException e){
            System.out.print("File error.");
        }
    }

    public void clearMenuFile() {
//       use this method to clear the menu file with each run
        try {
            PrintWriter pw = new PrintWriter(menuFile);
            pw.close();
        } catch (FileNotFoundException e) {
            System.out.println("File could not be found.");
        }
    }
    public void clearReqFile() {
        //        use this method to clear the request  file with each run
        try {
            PrintWriter pw = new PrintWriter(requestFile);
            pw.close();
        } catch (FileNotFoundException e) {
            System.out.println("File could not be found.");
        }
    }
    public void clearCompFile() {
        //        use this method to clear the complaint file with each run
        try {
            PrintWriter pw = new PrintWriter(complaintFile);
            pw.close();
        } catch (FileNotFoundException e) {
            System.out.println("File could not be found.");
        }
    }
}

class Admin {
    public void approveRequest(foodList menu, foodList requests, int reqPos, String allergen, int calories, double price) { //only to be used in menu list.
        foodNode R_pointer = requests.front;    //pointer for request list
        foodNode M_pointer = menu.front;         //pointer for menu
        int count = 1;

        if (R_pointer.link == null) {   //handles if the request list only has one node
            foodNode newnode = new foodNode(R_pointer.name, R_pointer.origin, allergen, calories, price);
            while (M_pointer.link != null) {    //traverse to the end of menu list
                M_pointer = M_pointer.link;
            }
            M_pointer.link = newnode; //after the properties are added, they can be added to the menu list
            menu.addMenuFile(newnode); //write new node to menu file
        }

        else {
            while (count != reqPos) {   //traverses the request list to find the specified node
                R_pointer = R_pointer.link;
                count++;
            }
            foodNode newnode = new foodNode(R_pointer.name, R_pointer.origin, allergen, calories, price);
            while (M_pointer.link != null) {    //traverse to the end of menu list
                M_pointer = M_pointer.link;
            }
            M_pointer.link = newnode; //after the properties are added, they can be added to the menu list
            menu.addMenuFile(newnode); //write new node to menu file
        }
        requests.reqDeleteAtPosition(reqPos); //remove the food from request file now that it is in the menu
    }
}

//class for the user methods
class User {
    String complaintFile = "Complaint.txt";
    void addCompFile(String complaint){
        try{
            FileWriter fw = new FileWriter(complaintFile, true);
            BufferedWriter bw = new BufferedWriter(fw);
            bw.write(complaint);
            bw.newLine();
            bw.close();
        }catch(FileNotFoundException e){
            System.out.println("File could not be found.");
        }
        catch(IOException e){
            System.out.println("File error.");
        }
    }
    foodNode getFoodAtIndex(foodList menu, int index){
        //method to get the food node at a specified index in the menu
        foodNode cur= menu.front;
        int count= 1;
        while(cur!=null && count<index){
            cur= cur.link;
            count++;}
        if(count==index && cur!=null){
            return cur;}
        else{
            System.out.println("Invalid food item index.");
            return null;
        }
    }
}
public class CafProjectFinal {
    public static void main(String[] args) {
        String complaintFile = "Complaint.txt";
        Scanner input = new Scanner(System.in);

        foodList menu = new foodList();
        foodList requests = new foodList();
        Admin admin = new Admin();
        User user = new User();

        menu.clearMenuFile();
        requests.clearReqFile();
        menu.clearCompFile();

    //populating the menu
        menu.addTail("Risotto", "Italy", "None", 250, 12.9);
        menu.addTail("Adobo", "Philippines", "Soy", 230, 13.9);
        menu.addTail("Biryani", "India", "Dairy", 350, 14.95);
        menu.addTail("Kabsa", "Saudi Arabia", "Nuts", 350, 12.95);

    //populating requests
        requests.addTail("Siopao", "Philippines");
        requests.addTail("Beef Noodle Soup", "Taiwan");
        requests.addTail("Ramen", "Japan");
        requests.addTail("Shawarma", "Turkey");


        // start iterating through the main menu in a loop
        while (true) {
            System.out.println("============================================\n\tCAFETERIA MANAGEMENT SYSTEM\t\n============================================");
            System.out.println("1. Admin \n2. User \n3. Exit");

            try{

                System.out.print(">>> Enter option: ");
                int userType = input.nextInt();

                if (userType == 1) { //Admin
                    // iterate through the admin menu in a loop
                    while (true){ //will keep looping until loop is broken out of
                        System.out.println("=================================");
                        System.out.println("Perform an action: \n1. Add menu item \n2. Delete menu item \n3. Generate Report \n4. Check requests \n5. Search for a particular food \n6. Check the number of foods on the menu \n7. Check complaints \n8. Exit");
                        System.out.println("=================================");
                        System.out.print(">>> Enter option: ");
                        int adminAction = input.nextInt();

                        //add menu item
                        if (adminAction == 1) {
                            System.out.println("Enter item name, origin, allergen, calories, and price");
                            System.out.println("(separate all allergens with commas)");
                            System.out.println("Example: \n>>> Name: Veggie Stir Fry \n>>> Origin: China \n>>> Allergen: Soy, gluten, sesame \n>>> Calories: 230 \n>>> Price: 12.00");
                            //note* user must press enter after every entry

                            System.out.println("==========================================");
                            input.nextLine();   //program skips over the name without it

                            System.out.print(">>> Name: ");
                            String name = input.nextLine();
                            System.out.print(">>> Origin: ");
                            String origin = input.nextLine();
                            System.out.print(">>> Allergen: ");
                            String allergen = input.nextLine();
                            System.out.print(">>> Calories: ");
                            int cals = input.nextInt();
                            System.out.print(">>> Price: ");
                            double price = input.nextDouble();

                            menu.addTail(name, origin, allergen, cals, price);
                        }

                        //delete menu item
                        else if (adminAction == 2){
                            //display all the items for the admin to pick from
                            System.out.println("==========================================");
                            System.out.println("Menu:");
                            menu.displayItems();

                            System.out.println("==========================================");
                            System.out.print("Enter the number of the item you want to delete: ");
                            int itemNum = input.nextInt();

                            if ((itemNum < 1) || (itemNum > menu.length())){
                                System.out.println("Invalid selection.");
                            }
                            else {
                                menu.deleteAtPosition(itemNum);
                                System.out.println("==========================================");
                                System.out.println("Updated menu:");
                                menu.displayItems();  //check if item was deleted by displaying the new menu
                            }
                        }

                        //generate a report
                        else if (adminAction == 3){
                            input.nextLine();
                            System.out.println("==========================================");
                            System.out.println("Generate a report of...\n1. All item names \n2. The countries of origin \n3. All item information ");
                            System.out.print(">>> Enter option: ");
                            int choice = input.nextInt();


                            if (choice == 1){
                                System.out.println("============REPORT============");
                                menu.displayItems();
                            }
                            else if (choice == 2){
                                System.out.println("============REPORT============");
                                menu.displayOrigins();
                            }
                            else if (choice == 3){
                                System.out.println("============REPORT============");
                                menu.displayAllInfo();
                            }
                            else{
                                System.out.println("Invalid input.");
                            }
                        }

                        //check requests and then ask if one is to be approved
                        else if (adminAction == 4){
                            System.out.println("==========================================");
                            System.out.println("Requests:");
                            requests.displayRequests();
                            int length = menu.length();

                            System.out.println("Enter the number of the request you would like to approve");
                            System.out.println("(0 if none)");
                            System.out.println("==========================================");

                            System.out.print(">>> Enter option: ");
                            int choice = input.nextInt();

                            // approve the request
                            if (choice >= 1){
                                input.nextLine();
                                System.out.print("Enter the allergens (comma delimited): ");
                                String allergen = input.nextLine();
                                System.out.print("Enter the calories per serving: ");
                                int calories = input.nextInt();
                                System.out.print("Enter the price: ");
                                double price = input.nextDouble();
                                admin.approveRequest(menu, requests, choice, allergen, calories, price);
                            }
                            else if ((choice < 0) || (choice > length)) {
                                // User inputted an invalid option so we will display the Admin menu again without performing any action.
                                System.out.println("==========================================");
                                System.out.println("Invalid input. Back to Admin menu.");
                            }
                            else {
                                // User does not want to approve a request so we will display the Admin menu again
                                System.out.println("==========================================");
                                System.out.println("Not approving any requests. Back to Admin menu.");
                            }
                        }

                        else if (adminAction == 5){ //search for a particular food
                            input.nextLine();
                            System.out.println("==========================================");
                            System.out.println("Enter the name of food you want to search for: ");
                            String searchItem = input.nextLine();

                            menu.checkAvailability(searchItem);
                        }

                        else if (adminAction == 6){
                            int menuLength = menu.length();
                            System.out.println("==========================================");
                            System.out.println("There are currently " +menuLength+ " items on the menu.");
                        }

                        else if (adminAction == 7){
                            System.out.println("=================================");
                            System.out.println("Complaints received:");
                            try {
                                BufferedReader reader = new BufferedReader(new FileReader(complaintFile));
                                String line;
                                int count = 1;
                                while ((line = reader.readLine()) != null) {
                                    System.out.println(count+". "+line);
                                    count++;
                                }
                                reader.close();
                            } catch (IOException e) {
                                System.out.println("An error occurred.");
                            }
                        }

                        // Go back to main menu.
                        else if (adminAction == 8){
                            break;
                        }

                        //display an error message for invalid input
                        if ((adminAction < 1) || (adminAction > 8)){
                            System.out.println("Invalid choice. Please select an action from 1 to 8.\n");
                        }

                    }
                }

                else if (userType == 2) { //User
                    // iterate through the user menu in a loop
                    while (true){

                        System.out.println("=================================");
                        System.out.println("Perform an action: \n1. Order two food items \n2. Inquire about a specific item \n3. Send in a complaint \n4. Request an item \n5. Exit");
                        System.out.print("=================================\n>>> Enter option: ");
                        int userAction = input.nextInt();

                        //display an error message for invalid input
                        if ((userAction < 1) || (userAction > 5)){
                            System.out.println("=================================");
                            System.out.println("Invalid choice. Please select an item from 1 to 5.\n");
                        }

                        //ordering two food items
                        else if (userAction == 1){
                            input.nextLine();
                            System.out.println("What would you like to order?\n Menu:");
                            menu.displayAllInfo();
                            System.out.println("==========================================");
                            System.out.print("Enter first item's number: \n>>> Item No. :");
                            foodNode food1= user.getFoodAtIndex(menu, input.nextInt());
                            System.out.print("Enter second item's number: \n>>> Item No. :");
                            foodNode food2= user.getFoodAtIndex(menu, input.nextInt());
                            if(food1!=null && food2!=null){
                                // Display selected items & total price
                                System.out.println("===========RECEIPT============\nYou have selected: \n1. "+food1.name+ ", SAR " + food1.price+"\n2. " + food2.name + ", SAR " + food2.price);
                                System.out.println("---------------------------------\nTotal Price: SAR "+(food1.price + food2.price)+"");
                            }
                            else
                                System.out.println("Invalid food item index. Please try again.");
                        }

                        //inquire about a specific item
                        else if (userAction == 2){
                            input.nextLine();
                            System.out.println("==========================================");
                            System.out.println("Enter the name of food you want to search for: ");
                            String searchItem = input.nextLine();

                            menu.checkAvailability(searchItem);
                        }

                        //send in a complaint
                        else if (userAction == 3){
                            input.nextLine();
                            System.out.println("Please let us know your thoughts. ");
                            System.out.print(">>> Complain here: ");
                            String complaint=input.nextLine();
                            //adding complaint to Complaint file
                            user.addCompFile(complaint);
                            System.out.println("----------------------------");
                            System.out.println("Complaint submitted.");
                        }

                        //request an item to be added to the menu
                        else if (userAction == 4){
                            input.nextLine();
                            System.out.println("Enter the name of the food you would like to request: ");
                            String requestName= input.nextLine();
                            System.out.println("Enter its country of origin: ");
                            String requestOrigin= input.nextLine();
                            //adding request to Requests file
                            requests.addTail(requestName, requestOrigin);
                            System.out.println("---------------------------");
                            System.out.println("Request submitted!");
                        }

                        //exit back to the main menu
                        else if (userAction == 5){
                            break;
                        }
                    }
                }

                else if (userType == 3){
                    break;
                }

            }catch(InputMismatchException e){
                System.out.println("Invalid input entered.");
            }

        }

    }
}



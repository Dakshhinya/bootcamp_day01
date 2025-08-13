import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;


public class Bill{
    public static void main(String[] args) throws IOException{

        String jsonFile = readFile("bill.json");
        JSONObject parseInput = new JSONObject(jsonFile);

        JSONArray userBill = parseInput.getJSONArray("bills");
        String dob = parseInput.getString("dob");

        String lastBillDate = getLastBillDate(userBill);

        int age = getAge(dob, lastBillDate);
        int ltv = getLTV(userBill);
        checkBirthday(userBill, dob);
        // parseInput.put("boughtForBirthday", isBoughtForBirthday);

        parseInput.put("age", age);
        parseInput.put("ltv", ltv);
        parseInput.put("lastBillDate", lastBillDate);


        System.out.print(parseInput);

    }

    private static String readFile(String filePath) throws IOException {
        return new String(Files.readAllBytes(Paths.get(filePath)));
    }

    public static String getLastBillDate (JSONArray userBill){
        String lastBillDate = null;
        for(int i = 0; i < userBill.length(); i++){
            JSONObject checkBill = userBill.getJSONObject(i);
            String billDate = checkBill.getString("date");
            
            if(lastBillDate == null || billDate.compareTo(lastBillDate) > 0){
                lastBillDate = billDate;
            }

        }
        return lastBillDate;
    }

    public static int getAge(String dob, String lastBillDate){
        String[] splitDOB = dob.split("-");
        int birthYear = Integer.parseInt(splitDOB[0]);
        int birthMonth = Integer.parseInt(splitDOB[1]);
        int birthDate = Integer.parseInt(splitDOB[2]);

        String[] splitDateTime = lastBillDate.split("T");
        String[] splitBillDate = splitDateTime[0].split("-");
        int billYear = Integer.parseInt(splitBillDate[0]);
        int billMonth = Integer.parseInt(splitBillDate[1]);
        int billDate = Integer.parseInt(splitBillDate[2]);
        int years = billYear - birthYear;

        return years;
    }

    public static int getLTV(JSONArray userBill){
        int ltv = 0;
        
         for(int i = 0; i < userBill.length(); i++ ){
            JSONObject bill = userBill.getJSONObject(i);
            String billDate = bill.getString("date");

            JSONArray products = bill.getJSONArray("products");
            String discountPercentage = bill.getString("discount").replace("%","");
            int discount = Integer.parseInt(discountPercentage);
            int grossTotal = 0;
            int payableAmount = 0;

            for(int j = 0;j < products.length(); j++){
                int totalAmount = 0;
                JSONObject separateBill = products.getJSONObject(j);
                int price = separateBill.getInt("price");
                int quantity = separateBill.getInt("quantity");
                int taxAmount = separateBill.getInt("taxAmt");

                int amount = price * quantity;

                grossTotal += getGrossTotal(amount, taxAmount);
                int discountPrice = applyDiscount(discount, amount);
                int paidAmount = getGrossTotal(amount, taxAmount) - discountPrice;
                separateBill.put("paidAmount", paidAmount);
                payableAmount += paidAmount;
                
            }
            bill.put("grossTotal", grossTotal);
            bill.put("payableAmount", payableAmount);

            ltv += payableAmount;
         }

         return ltv;
    }

    public static int getGrossTotal(int amount, int taxAmount){
        int totalAmount = 0;
        totalAmount = amount + taxAmount;
        return totalAmount;
    }

    public static int applyDiscount(int discount, int amount){
        int discountPrice = (discount*amount) / 100;
        return discountPrice;
    }

    public static void checkBirthday(JSONArray userBill, String dob){
        int isLessThan = 30;
        boolean isBoughtForBirthday = false;

        String[] splitDOB = dob.split("-");
        int birthYear = Integer.parseInt(splitDOB[0]);
        int birthMonth = Integer.parseInt(splitDOB[1]);
        int birthDate = Integer.parseInt(splitDOB[2]);

        for(int i = 0; i < userBill.length(); i++){
            JSONObject getBill = userBill.getJSONObject(i);
            String billDates = getBill.getString("date");

            String[] splitDateTime = billDates.split("T");
            String[] splitBillDate = splitDateTime[0].split("-");

            int billMonth = Integer.parseInt(splitBillDate[1]);
            int billDate = Integer.parseInt(splitBillDate[2]);
            int billYear = Integer.parseInt(splitBillDate[0]);

            LocalDate checkBillDate = LocalDate.of(billYear, billMonth, billDate);
            LocalDate checkBirthDate = LocalDate.of(billYear, birthMonth, birthDate);
            
            long daysDifference = Math.abs(ChronoUnit.DAYS.between(checkBillDate, checkBirthDate));

            isBoughtForBirthday = daysDifference <= isLessThan;
            getBill.put("boughtForBirthday", isBoughtForBirthday);
        }
        
    }
    
}
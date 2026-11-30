import java.io.IOException;
import com.google.gson.Gson;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;

void main(String[] args) throws Exception {

    // One client is reused for every request: all five courts and every ingredient lookup
    HttpClient client = HttpClient.newHttpClient();

    String[] courts = {"Wiley", "Earhart", "Ford", "Hillenbrand", "Windsor"};
    String[] meatWords = {"chicken", "beef", "pork", "turkey", "bacon", "ham", "gelatin", "lard"};
    int days = 1;
    if (args.length > 0 && args[0].equals("week")) {
        days = 7;
    }

    for (int d = 0; d < days; d++) {    
        String date = LocalDate.now().plusDays(d).toString();
        boolean foundAny = false;
        IO.println("=== " + date + " ===");
        
        for (String court : courts) { 
            // Ask for JSON explicitly. Without this header the API picks the format, and browsers get XML

            HttpRequest request = HttpRequest.newBuilder().uri(URI.create("https://api.hfs.purdue.edu/menus/v2/locations/" + court + "/" + date)).header("Accept", "application/json").build();
            
            
            HttpResponse<String> response;
            try {
                response = client.send(request, HttpResponse.BodyHandlers.ofString());
            } catch (IOException e) {
                IO.println("Could not reach Purdue's dining API. Check your internet connection.");
                return;
            }


            if (response.statusCode() != 200) {
                IO.println(court + ": menu unavailable (status " + response.statusCode() + ")");
                continue;
            }

            Menu menu = new Gson().fromJson(response.body(), Menu.class);
            // Closed courts (like over break) come back with no meals
            if (menu.Meals == null) continue;

            for (Meal m : menu.Meals) {
                for (Station s : m.Stations) {
                    for (Item i : s.Items) {
                        // Items without posted nutrition data have no allergen list, so they can't be confirmed as seafood
                        if (i.Allergens == null) continue;

                        boolean isSeafood = false;
                        for (Allergen a : i.Allergens) {
                            if (a.Value && (a.Name.equals("Fish") || a.Name.equals("Shellfish"))) {
                                isSeafood = true;
                            }
                        }

                        if (isSeafood) {
                            // Seafood can still be cooked with chicken base or other meat, so check the actual ingredients
                            HttpRequest itemIngredientRequest = HttpRequest.newBuilder().uri(URI.create("https://api.hfs.purdue.edu/menus/v2/items/" + i.ID)).header("Accept", "application/json").build();
                            HttpResponse<String> itemIngredientResponse = client.send(itemIngredientRequest, HttpResponse.BodyHandlers.ofString());
                            ItemDetails details = new Gson().fromJson(itemIngredientResponse.body(), ItemDetails.class);

                            // No ingredients posted means we can't confirm it's meat-free, so skip it
                            if (details.Ingredients == null) continue;
                            boolean hasMeat = false;

                            for (String meats : meatWords) {
                                if (details.Ingredients.toLowerCase().contains(meats)) {
                                    hasMeat = true;
                                }
                            }
                        
                            if (!hasMeat) { 
                                foundAny = true;
                                IO.println(court + " | " + m.Name + " | " + s.Name + " | " + i.Name);
                            }
                        }
                    }
                }
            }
        }
        if (!foundAny) {
           IO.println("No meat-free seafood at any dining court on " + date + ".");
        }
    }    
}
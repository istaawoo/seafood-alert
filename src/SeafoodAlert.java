import com.google.gson.Gson;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

void main() throws Exception {

    // 1. Making the HttpClient which would be the equivalent of you opening up a browser window 
    HttpClient client = HttpClient.newHttpClient();

    // 2. build the request which would be the equivalent of you entering the url: https://api.hfs.purdue.edu/menus/v2/locations/Wiley/2026-11-30
    HttpRequest request = HttpRequest.newBuilder().uri(URI.create("https://api.hfs.purdue.edu/menus/v2/locations/Hillenbrand/2026-11-30")).header("Accept", "application/json").build();
    //URI = Uniform resource identifier (Java's web address)
    //One interesting thing that I encountered was adding the `.header accept, application/json`. That syntax was necessary because if you actually go to the website (the URL that I mentioned), it will give you an XML file, and our code is built on JSON. The server picks the format by itself, and the browser gets XML. That's why we need this line of code to specifically specify that we want JSON. 
    
    // 3. send it and store the response which would be the equivalent of you pressing enter and waiting 
    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
    //Actually pressing enter and specifying you want it as a string

    // 4. print the status code, then the body equivalent to reading webpage.
    IO.println(response.statusCode()); //200 is working well; 404 is error not found, 500 is purdue server down etc
    //IO.println(response.body()); //the actual contents of the JSON data/webpage you see

    Menu menu = new Gson().fromJson(response.body(), Menu.class);
    //Make a menu that uses Gson to translate from Json who first needs the raw text and the blueprint class to fill into

    for (Meal m : menu.Meals) {
        for (Station s : m.Stations) {
            for (Item i : s.Items) {
                if (i.Allergens == null) continue;

                boolean isSeafood = false;
                for (Allergen a : i.Allergens) {
                    if (a.Value && (a.Name.equals("Fish") || a.Name.equals("Shellfish"))) {
                        isSeafood = true;
                    }
                }

                if (isSeafood) {
                    HttpRequest itemIngredientRequest = HttpRequest.newBuilder().uri(URI.create("https://api.hfs.purdue.edu/menus/v2/items/" + i.ID)).header("Accept", "application/json").build();
                    HttpResponse<String> itemIngredientResponse = client.send(itemIngredientRequest, HttpResponse.BodyHandlers.ofString());
                    ItemDetails details = new Gson().fromJson(itemIngredientResponse.body(), ItemDetails.class);
                    
                    if (details.Ingredients == null) continue;
                    String[] meatWords = {"chicken", "beef", "pork", "turkey", "bacon", "ham", "gelatin", "lard"};
                    boolean hasMeat = false;

                    for (String meats : meatWords) {
                        if (details.Ingredients.toLowerCase().contains(meats)) {
                            hasMeat = true;
                        }
                    }
                
                    if (!hasMeat) { 
                        IO.println(m.Name + " | " + s.Name + " | " + i.Name);
                    }
                }
            }
        }
    }

}
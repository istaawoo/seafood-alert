# Seafood Alert

A Java command-line tool that checks every Purdue dining court's menu and lists the seafood dishes that contain no meat.

## The Problem

Due to religious and personal reasons, I don't eat most of the meat on Purdue's campus except seafood, meaning seafood is one of the few proteins I can eat. Which means I specifically try to seek out seafood to maintain good nutritional practice and to be healthy. However, it is very difficult to go through all five dining courts and all three times of the day they're open for the 3 meals and all the stations and all of the items in the stations and find which ones and where and what time I can expect to find seafood that I can eat for good protein. However, not only that, sometimes, like the shrimp fajitas at Wiley and the tilapia Veracruz at Wiley as well, sometimes even the seafood items contain meat, like chicken stock or chicken fat or powdered chicken, which makes it impermissible for me to eat. And so on top of the work I would have to do to find out which court, what time of day, what station, and what there is, I have to then dig through the ingredients list and look at if it is truly, purely seafood or if there's some random stuff sprinkled in there. 

## How It Works

This is the solution. Using Purdue's API for dining courts, we have access to quite a lot of information, including the menu and the items for each dining court and when they're being served, along with their entire list of ingredients, where we can easily look at the ingredients and scan them using code. So I don't have to dig through an actual essay worth of lists of sketchy ingredients to see if I can actually eat something. In terms of how it works, essentially using this API, it will for each dining court look at the menu in, scan through the allergens that are attached to each menu item and only keep those tagged with the fish or shellfish allergen. And for each one of those, it will look at the entire ingredient list for them and drop anything containing a meat word. Then it just prints out what's left, where it is, when, and at what station its being served.

![System Diagram](docs/system-diagram.drawio.png)

## Tech Stack

| Area | Choice |
| --- | --- |
| Language | Java (JDK 25 or newer) |
| HTTP requests | `java.net.http.HttpClient` (built into Java) |
| JSON parsing | Gson 2.11.0 (included in `lib/`) |
| Data source | Purdue Dining API (`api.hfs.purdue.edu/menus/v2`), public, no key needed |
| Output | Printed to the terminal |

## Setup

1. Install JDK 25 or newer from https://adoptium.net and check it with `javac -version`.
2. Clone the repo:
   ```
   git clone https://github.com/istaawoo/seafood-alert.git
   cd seafood-alert
   ```
3. Compile:
   ```
   javac -cp "lib/gson-2.11.0.jar" -d out src/*.java
   ```
4. Run for today:
   - Windows: `java -cp "out;lib/gson-2.11.0.jar" SeafoodAlert`
   - Mac/Linux: `java -cp "out:lib/gson-2.11.0.jar" SeafoodAlert`
5. Run for the next 7 days by adding `week` to the end:
   - Windows: `java -cp "out;lib/gson-2.11.0.jar" SeafoodAlert week`
   - Mac/Linux: `java -cp "out:lib/gson-2.11.0.jar" SeafoodAlert week`

## Example

Running `SeafoodAlert week`:

```
=== 2026-11-29 ===
Ford | Dinner | International Market | Thai Yellow Shrimp Curry
=== 2026-11-30 ===
Earhart | Dinner | The Gallery | Potsticker Sauce
Hillenbrand | Lunch | Power Up | Greek Mozzarella Fish
Hillenbrand | Late Lunch | Power Up | Greek Mozzarella Fish
Hillenbrand | Dinner | Power Up | Greek Mozzarella Fish
=== 2026-12-01 ===
Earhart | Lunch | Granite Grill | Popcorn Shrimp
Earhart | Lunch | The Gallery | Potsticker Sauce
Earhart | Dinner | Granite Grill | Alaskan Salmon Burger
Earhart | Dinner | The Gallery | Potsticker Sauce
Windsor | Lunch | Pasta Bar | Tail-Off Shrimp
Windsor | Late Lunch | Pasta Bar | Tail-Off Shrimp
Windsor | Dinner | Pasta Bar | Tail-Off Shrimp
=== 2026-12-02 ===
Wiley | Lunch | Classic Flavors | Potsticker Sauce
Wiley | Lunch | Gluten Friendly | Fish with Ginger and Scallions
Wiley | Dinner | Gluten Friendly | Fish with Ginger and Scallions
Hillenbrand | Dinner | Big Bytes | Potsticker Sauce
Windsor | Lunch | Regent Grill | Burger Salmon
Windsor | Late Lunch | Regent Grill | Burger Salmon
Windsor | Dinner | Regent Grill | Burger Salmon
=== 2026-12-03 ===
Wiley | Dinner | Gluten Friendly | Tuscan Butter Shrimp
Ford | Lunch | Pot?to, Potäto | Thai Red Curry Sauce
=== 2026-12-04 ===
Earhart | Dinner | Heartland Classics | Blackened Tilapia
Earhart | Dinner | The Gallery | Potsticker Sauce
Ford | Lunch | BoilerQ | Panko Breaded Fish
Ford | Dinner | BoilerQ | Panko Breaded Fish
=== 2026-12-05 ===
Wiley | Lunch | Classic Flavors | Marshall's Honey Mustard
Ford | Lunch | International Market | Bang Bang Shrimp
```

## Changes From the Original Plan

The original plan required sending the results to Telegram  and having a complex mechanism to track the already sent items in a notify.txt file and to run automatically every single morning as a cron job. For the sake of this project and scope, considering the fact that it will take a lot of work to set up on Telegram, all for the TAs to not be able to access it to grade it, it makes much more sense to simply print the results to the terminal and add the feature of being able to see multiple days ahead. And I've moved those three features to the roadmap instead.

## Roadmap

- [x] Fetch a dining court's menu from the Purdue Dining API
- [x] Parse the menu JSON with Gson
- [x] Filter to items with the Fish or Shellfish allergen
- [x] Check each seafood item's ingredients and remove anything containing meat
- [x] Check all five dining courts
- [x] Handle closed courts, unavailable menus, and no internet
- [x] Weekly lookahead with the `week` argument (Schedule feature)
- [ ] Screen unwanted results that made it through
- [ ] Send results to my phone with a Telegram bot
- [ ] Skip items I've already been told about (notified.txt)
- [ ] Run automatically every morning with Windows Task Scheduler
- [ ] Config file for custom meat keywords and favorite dining courts
- [ ] Integrate into my personal food app

## Demo

[Video walkthrough on YouTube](https://www.youtube.com/watch?v=YaqhYZk3NA0)
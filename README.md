# Crates
![CurseForge Downloads](https://img.shields.io/curseforge/dt/954269?logo=curseforge&label=CurseForge&suffix=%20&style=flat&color=242629&labelColor=F16436&logoColor=1C1C1C)

### Now that I made this I realize its just a simpler version of storage drawers. Oh well, this fits better for a cozy feel anyway.

# Features
## - Adds crates that can hold up to 8 stacks of materials
⚠️The crates won't be able to hold all items only ones defined by the datapack, idea was the crates are only supposed to hold raw materials
## - Visible filling up as crate gets full, as well as comparator signal
![image](https://media.forgecdn.net/attachments/description/null/description_537183b2-0be0-4523-a954-af044b0b6d94.png)

## - Picking up Crates
![image](https://media.forgecdn.net/attachments/description/null/description_4bb75711-ebbf-4723-b503-e83fa7a26526.png)

## - Crates are data-driven
![image](https://media.forgecdn.net/attachments/description/null/description_54cd099b-cf47-4c8b-92ff-38f39973052b.png)
The json format:
```
{
  "values": [
    {
      "id": "farmersdelight:cabbage_crate",
      "count": 9
    }
  ],
  "output": "farmersdelight:cabbage",
  "fill_texture": "farmersdelight:block/cabbage_crate_top"
}
```
This means a cabbage_crate will deposit 9 cabbages into the crate, the crate will only hold cabbages so right click will retrieve cabbages. The 1:1 cabbage input is implicit so output, any output will deposit 1 when inputted. fill_texture is the texture to use for filling up the crate. These json files should be defined under `data/[yourmod]/crates`

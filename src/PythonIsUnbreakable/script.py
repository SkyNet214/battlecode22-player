robots = ["Miner", "Soldier", "Laboratory", "Watchtower", "Builder", "Sage"]
template = open("Archon.java", "r").read()
for i in robots:
    filename = i + ".java"
    content = template.replace("Archon", i)
    f = open(filename, "w")
    f.write(content)
    f.close()

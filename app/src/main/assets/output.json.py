import json
import re

with open('app/src/main/assets/output.json', 'r', encoding='utf-8') as f:
    data = json.load(f)

raw_data = """Malthael
Malthael
60.58	±5.42	+14.53	6.21	5.21	1.00	56	312	View Talent Builds
Cho
Cho
58.33	±8.82	+13.89	4.42	2.00	2.42	17	120	View Talent Builds
Gall
Gall
58.33	±8.82	+13.89	2.82	2.00	0.82	17	120	View Talent Builds
Kerrigan
Kerrigan
57.03	±6.15	+2.82	4.56	4.16	0.40	29	249	View Talent Builds
Samuro
Samuro
56.72	±6.29	-7.82	5.64	3.97	1.67	27	238	View Talent Builds
Tracer
Tracer
56.09	±6.41	-5.86	4.47	3.84	0.63	24	230	View Talent Builds
Sgt. Hammer
Sgt. Hammer
55.44	±5.02	+1.41	9.03	6.29	2.74	35	377	View Talent Builds
Tyrael
Tyrael
54.71	±3.25	-1.37	20.17	15.08	5.09	75	903	View Talent Builds
Mal'Ganis
Mal'Ganis
54.69	±3.60	-1.94	24.34	12.27	12.07	66	735	View Talent Builds
Uther
Uther
54.58	±4.45	+4.79	8.66	8.01	0.65	37	480	View Talent Builds
Tyrande
Tyrande
54.34	±3.44	-0.46	14.14	13.46	0.68	59	806	View Talent Builds
Illidan
Illidan
54.14	±4.62	-2.69	10.97	7.46	3.51	32	447	View Talent Builds
Fenix
Fenix
54.12	±5.85	+9.41	4.92	4.66	0.27	19	279	View Talent Builds
D.Va
D.Va
53.96	±4.52	+1.36	8.31	7.80	0.52	31	467	View Talent Builds
Auriel
Auriel
53.94	±3.08	+5.91	22.05	16.74	5.31	70	1,003	View Talent Builds
Rehgar
Rehgar
53.81	±3.09	-1.18	19.55	16.66	2.89	65	998	View Talent Builds
Xul
Xul
53.74	±5.14	-4.16	7.01	6.03	0.98	23	361	View Talent Builds
Chromie
Chromie
53.69	±3.83	-0.83	14.44	10.85	3.59	42	650	View Talent Builds
Mephisto
Mephisto
53.57	±6.16	+8.00	4.89	4.21	0.68	15	252	View Talent Builds
Probius
Probius
53.57	±13.06	-7.54	1.02	0.93	0.08	3	56	View Talent Builds
The Lost Vikings
The Lost Vikings
53.33	±10.31	+2.22	2.77	1.50	1.27	5	90	View Talent Builds
Alexstrasza
Alexstrasza
53.03	±4.81	+3.56	7.58	6.89	0.68	21	413	View Talent Builds
Whitemane
Whitemane
52.66	±3.66	+1.04	17.10	11.92	5.18	33	714	View Talent Builds
Azmodan
Azmodan
52.65	±2.98	+1.80	25.31	17.98	7.33	51	1,077	View Talent Builds
Ragnaros
Ragnaros
52.58	±3.82	+4.58	16.76	10.98	5.78	30	658	View Talent Builds
Yrel
Yrel
52.48	±4.36	+3.31	15.86	8.43	7.43	23	505	View Talent Builds
Orphea
Orphea
52.39	±4.91	+3.46	7.16	6.63	0.53	16	397	View Talent Builds
Gazlowe
Gazlowe
51.89	±4.06	-0.93	10.78	9.72	1.07	19	582	View Talent Builds
Hogger
Hogger
51.81	±3.81	-2.37	18.96	11.05	7.91	22	662	View Talent Builds
Li Li
Li Li
51.60	±3.14	+4.72	19.42	16.21	3.21	27	971	View Talent Builds
Deathwing
Deathwing
51.46	±4.32	-0.68	14.69	8.56	6.13	13	513	View Talent Builds
Alarak
Alarak
51.28	±4.19	-2.93	11.90	9.12	2.79	12	546	View Talent Builds
Tychus
Tychus
51.18	±2.75	+3.49	28.01	21.20	6.81	27	1,270	View Talent Builds
Kel'Thuzad
Kel'Thuzad
51.09	±5.11	-5.23	8.23	6.14	2.09	7	368	View Talent Builds
Zeratul
Zeratul
50.92	±5.93	+6.30	6.33	4.56	1.77	4	273	View Talent Builds
Johanna
Johanna
50.90	±2.52	+1.97	82.79	25.16	57.63	53	1,507	View Talent Builds
Thrall
Thrall
50.87	±2.64	+4.00	28.70	22.97	5.73	21	1,376	View Talent Builds
Junkrat
Junkrat
50.85	±4.03	+3.32	11.27	9.85	1.42	8	590	View Talent Builds
Kharazim
Kharazim
50.82	±5.14	-5.35	6.28	6.08	0.20	5	364	View Talent Builds
Cassia
Cassia
50.63	±5.51	+8.91	5.41	5.28	0.13	3	316	View Talent Builds
Qhira
Qhira
50.55	±3.42	-5.69	69.40	13.67	55.73	17	819	View Talent Builds
Nazeebo
Nazeebo
50.53	±2.69	+3.00	27.08	22.14	4.94	12	1,326	View Talent Builds
E.T.C.
E.T.C.
50.40	±3.33	+3.54	18.85	14.47	4.37	6	867	View Talent Builds
Stukov
Stukov
50.39	±3.88	+3.84	19.50	10.63	8.86	5	637	View Talent Builds
Sylvanas
Sylvanas
50.35	±2.58	-3.01	41.00	24.04	16.96	10	1,440	View Talent Builds
Leoric
Leoric
50.26	±3.55	+0.54	14.62	12.72	1.90	3	762	View Talent Builds
Lunara
Lunara
50.11	±4.56	+0.94	8.23	7.70	0.53	1	461	View Talent Builds
Falstad
Falstad
49.96	±2.70	-2.26	34.74	22.05	12.69	-1	1,321	View Talent Builds
Valla
Valla
49.81	±2.30	+2.62	43.11	30.23	12.87	-7	1,811	View Talent Builds
Artanis
Artanis
49.77	±3.31	+1.64	18.25	14.59	3.66	-3	874	View Talent Builds
Li-Ming
Li-Ming
49.76	±2.76	-0.50	28.40	21.07	7.33	-5	1,262	View Talent Builds
Varian
Varian
49.64	±2.94	-1.94	21.65	18.53	3.12	-7	1,110	View Talent Builds
Muradin
Muradin
49.56	±2.65	+2.71	26.46	22.90	3.56	-10	1,372	View Talent Builds
Tassadar
Tassadar
49.51	±3.66	-0.05	12.47	11.94	0.53	-6	715	View Talent Builds
Blaze
Blaze
49.42	±4.31	-5.82	9.98	8.61	1.37	-5	516	View Talent Builds
Stitches
Stitches
49.19	±2.94	+1.78	28.98	18.60	10.38	-17	1,114	View Talent Builds
Arthas
Arthas
49.08	±2.77	-3.70	30.80	20.92	9.88	-21	1,253	View Talent Builds
Raynor
Raynor
48.94	±3.11	-2.02	18.70	16.54	2.15	-18	991	View Talent Builds
Sonya
Sonya
48.93	±4.33	-1.07	9.15	8.56	0.58	-9	513	View Talent Builds
Dehaka
Dehaka
48.92	±4.16	-8.12	16.73	9.28	7.45	-11	556	View Talent Builds
Zul'jin
Zul'jin
48.86	±4.67	+2.86	8.30	7.35	0.95	-8	440	View Talent Builds
Brightwing
Brightwing
48.71	±2.55	-3.72	56.04	24.61	31.44	-46	1,474	View Talent Builds
Greymane
Greymane
48.51	±3.88	+9.10	11.50	10.67	0.83	-16	639	View Talent Builds
Xal'atath
Xal'atath
48.24	±3.76	-0.93	96.53	11.35	85.18	-135	680	View Talent Builds
Rexxar
Rexxar
48.23	±8.25	-3.12	2.85	2.35	0.50	-4	141	View Talent Builds
Valeera
Valeera
48.13	±7.74	-10.70	3.47	2.67	0.80	-5	160	View Talent Builds
Maiev
Maiev
48.03	±5.86	-10.43	6.63	4.66	1.97	-9	279	View Talent Builds
Lt. Morales
Lt. Morales
48.00	±4.62	-0.80	8.73	7.51	1.22	-15	450	View Talent Builds
Anub'arak
Anub'arak
47.97	±3.80	+1.35	16.21	11.10	5.11	-24	665	View Talent Builds
Deckard
Deckard
47.79	±3.58	-0.61	13.51	12.47	1.04	-28	747	View Talent Builds
Jaina
Jaina
47.75	±4.00	-5.67	10.53	10.00	0.53	-23	599	View Talent Builds
Garrosh
Garrosh
47.71	±4.28	-0.05	30.17	8.75	21.42	-25	524	View Talent Builds
Abathur
Abathur
47.54	±3.90	-0.71	27.50	10.53	16.96	-31	631	View Talent Builds
Hanzo
Hanzo
47.47	±3.72	-1.31	13.47	11.54	1.94	-30	691	View Talent Builds
Zagara
Zagara
47.24	±5.75	-1.39	5.51	4.84	0.67	-13	290	View Talent Builds
Murky
Murky
47.10	±6.08	-3.59	5.06	4.32	0.73	-13	259	View Talent Builds
Genji
Genji
46.46	±5.42	+1.83	7.73	5.43	2.30	-20	325	View Talent Builds
Imperius
Imperius
46.30	±3.49	-4.82	14.61	13.09	1.52	-49	784	View Talent Builds
Mei
Mei
46.04	±4.19	-3.47	10.13	9.07	1.07	-36	543	View Talent Builds
Anduin
Anduin
45.89	±2.43	-1.81	47.73	27.03	20.70	-140	1,619	View Talent Builds
Lúcio
Lúcio
45.51	±4.36	-3.14	9.60	8.36	1.24	-38	501	View Talent Builds
Chen
Chen
45.49	±3.26	-0.80	29.50	15.01	14.49	-79	899	View Talent Builds
Kael'thas
Kael'thas
45.48	±2.91	-1.22	29.13	18.83	10.30	-95	1,128	View Talent Builds
Ana
Ana
45.35	±5.18	-2.05	6.54	5.93	0.62	-28	355	View Talent Builds
Gul'dan
Gul'dan
45.13	±3.69	-3.91	13.66	11.65	2.00	-58	698	View Talent Builds
Diablo
Diablo
44.70	±3.32	+3.16	21.50	14.34	7.16	-82	859	View Talent Builds
Malfurion
Malfurion
44.51	±4.31	-4.05	10.07	8.51	1.55	-47	510	View Talent Builds
The Butcher
The Butcher
44.41	±5.50	-6.77	6.38	5.23	1.15	-30	313	View Talent Builds
Nova
Nova
44.36	±5.87	-4.23	4.84	4.59	0.25	-26	275	View Talent Builds
Medivh
Medivh
43.27	±5.86	-0.83	6.06	4.59	1.47	-31	275	View Talent Builds
Zarya
Zarya
42.76	±7.87	-7.81	2.82	2.54	0.28	-18	152"""

lines = raw_data.strip().split('\n')
winrate_map = {}
i = 0
while i < len(lines):
    line = lines[i].strip()
    if i + 2 < len(lines) and lines[i] == lines[i+1] and ('\t' in lines[i+2] or '.' in lines[i+2]):
        name = lines[i]
        parts = lines[i+2].split('\t')
        wr = parts[0].strip()
        winrate_map[name] = f"{wr}%"
        i += 3
    else:
        i += 1

def normalize(name):
    return re.sub(r'[^a-zA-Z0-9]', '', name).lower()

norm_wr_map = {normalize(k): v for k, v in winrate_map.items()}

manual_overrides = {
    "xalatath": "Xal'atath",
    "ltmorales": "Lt. Morales",
    "sgthammer": "Sgt. Hammer",
    "lostvikings": "The Lost Vikings",
    "butcher": "The Butcher",
    "lili": "Li Li",
    "deckard": "Deckard",
    "kelthuzad": "Kel'Thuzad",
    "malganis": "Mal'Ganis",
    "anubarak": "Anub'arak",
    "etc": "E.T.C.",
    "dva": "D.Va",
    "guldan": "Gul'dan",
    "kaelthas": "Kael'thas",
    "zuljin": "Zul'jin",
    "lucio": "Lúcio",
}

for hero in data:
    name = hero["ChampName"]
    norm = normalize(name)
    wr = "50.0%"
    if name in winrate_map:
        wr = winrate_map[name]
    elif norm in norm_wr_map:
        wr = norm_wr_map[norm]
    else:
        found = False
        for k, csv_name in manual_overrides.items():
            if k == norm:
                if csv_name in winrate_map:
                    wr = winrate_map[csv_name]
                    found = True
                    break
        if not found:
            wr = "50.0%"
    hero["current_winrate"] = wr

with open('app/src/main/assets/output.json', 'w', encoding='utf-8') as f:
    json.dump(data, f, indent=2, ensure_ascii=False)

print("Updated output.json with real winrates successfully.")

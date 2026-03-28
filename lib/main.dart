import 'package:flutter/material.dart';
import 'package:hive_flutter/hive_flutter.dart';
import 'package:provider/provider.dart';

import 'models/pet.dart';
import 'models/vaccine.dart';
import 'models/visit.dart';
import 'models/note.dart';
import 'providers/pet_provider.dart';
import 'providers/vaccine_provider.dart';
import 'providers/visit_provider.dart';
import 'providers/note_provider.dart';
import 'providers/step_provider.dart';
import 'screens/home/home_screen.dart';
import 'screens/pet/pet_screen.dart';
import 'screens/settings/settings_screen.dart';

void main() async {
  WidgetsFlutterBinding.ensureInitialized();
  await Hive.initFlutter();

  Hive.registerAdapter(PetAdapter());
  Hive.registerAdapter(VaccineAdapter());
  Hive.registerAdapter(VisitAdapter());
  Hive.registerAdapter(NoteAdapter());

  final petProvider = PetProvider();
  final vaccineProvider = VaccineProvider();
  final visitProvider = VisitProvider();
  final noteProvider = NoteProvider();
  final stepProvider = StepProvider();

  await Future.wait([
    petProvider.init(),
    vaccineProvider.init(),
    visitProvider.init(),
    noteProvider.init(),
    stepProvider.init(),
  ]);

  runApp(
    MultiProvider(
      providers: [
        ChangeNotifierProvider.value(value: petProvider),
        ChangeNotifierProvider.value(value: vaccineProvider),
        ChangeNotifierProvider.value(value: visitProvider),
        ChangeNotifierProvider.value(value: noteProvider),
        ChangeNotifierProvider.value(value: stepProvider),
      ],
      child: const MyPetApp(),
    ),
  );
}

class MyPetApp extends StatelessWidget {
  const MyPetApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'MyPet',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        colorSchemeSeed: const Color(0xFF4CAF50),
        useMaterial3: true,
        brightness: Brightness.light,
      ),
      darkTheme: ThemeData(
        colorSchemeSeed: const Color(0xFF4CAF50),
        useMaterial3: true,
        brightness: Brightness.dark,
      ),
      home: const MainScreen(),
    );
  }
}

class MainScreen extends StatefulWidget {
  const MainScreen({super.key});

  @override
  State<MainScreen> createState() => _MainScreenState();
}

class _MainScreenState extends State<MainScreen> {
  int _currentIndex = 0;

  final _screens = const [
    HomeScreen(),
    PetScreen(),
    SettingsScreen(),
  ];

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: _screens[_currentIndex],
      bottomNavigationBar: NavigationBar(
        selectedIndex: _currentIndex,
        onDestinationSelected: (index) {
          setState(() => _currentIndex = index);
        },
        destinations: const [
          NavigationDestination(
            icon: Icon(Icons.home_outlined),
            selectedIcon: Icon(Icons.home),
            label: 'Home',
          ),
          NavigationDestination(
            icon: Icon(Icons.pets_outlined),
            selectedIcon: Icon(Icons.pets),
            label: 'Pet',
          ),
          NavigationDestination(
            icon: Icon(Icons.settings_outlined),
            selectedIcon: Icon(Icons.settings),
            label: 'Settings',
          ),
        ],
      ),
    );
  }
}

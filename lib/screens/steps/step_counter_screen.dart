import 'dart:async';
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'package:pedometer_2/pedometer_2.dart';

import '../../providers/pet_provider.dart';
import '../../providers/step_provider.dart';

class StepCounterScreen extends StatefulWidget {
  const StepCounterScreen({super.key});

  @override
  State<StepCounterScreen> createState() => _StepCounterScreenState();
}

class _StepCounterScreenState extends State<StepCounterScreen> {
  StreamSubscription<int>? _subscription;
  final Pedometer _pedometer = Pedometer();
  int _currentSensorSteps = 0;

  @override
  void initState() {
    super.initState();
    _initPedometer();
  }

  void _initPedometer() {
    _subscription = _pedometer.stepCountStream().listen((steps) {
      setState(() => _currentSensorSteps = steps);
      final stepProvider = context.read<StepProvider>();
      if (stepProvider.isTracking) {
        stepProvider.updateSteps(_currentSensorSteps);
      }
    });
  }

  @override
  void dispose() {
    _subscription?.cancel();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final stepProvider = context.watch<StepProvider>();
    final pet = context.watch<PetProvider>().pet;
    final theme = Theme.of(context);
    final calories = pet != null ? stepProvider.calculateCalories(pet.weight) : 0.0;

    return Scaffold(
      appBar: AppBar(title: const Text('Activity Tracker')),
      body: Padding(
        padding: const EdgeInsets.all(24),
        child: Column(
          children: [
            const Spacer(),
            Container(
              width: 200,
              height: 200,
              decoration: BoxDecoration(
                shape: BoxShape.circle,
                color: theme.colorScheme.primaryContainer,
              ),
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  Icon(Icons.directions_walk, size: 40, color: theme.colorScheme.primary),
                  const SizedBox(height: 8),
                  Text(
                    '${stepProvider.steps}',
                    style: theme.textTheme.headlineLarge?.copyWith(
                      fontWeight: FontWeight.bold,
                      color: theme.colorScheme.primary,
                    ),
                  ),
                  Text('steps', style: theme.textTheme.bodyLarge),
                ],
              ),
            ),
            const SizedBox(height: 32),
            Card(
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Row(
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    Icon(Icons.local_fire_department, color: theme.colorScheme.error),
                    const SizedBox(width: 8),
                    Text(
                      '${calories.toStringAsFixed(1)} cal',
                      style: theme.textTheme.titleLarge,
                    ),
                  ],
                ),
              ),
            ),
            if (pet == null)
              Padding(
                padding: const EdgeInsets.only(top: 8),
                child: Text(
                  'Register a pet with weight to calculate calories',
                  style: theme.textTheme.bodySmall?.copyWith(
                    color: theme.colorScheme.outline,
                  ),
                ),
              ),
            const Spacer(),
            Row(
              children: [
                Expanded(
                  child: FilledButton.icon(
                    onPressed: stepProvider.isTracking
                        ? null
                        : () => stepProvider.startTracking(_currentSensorSteps),
                    icon: const Icon(Icons.play_arrow),
                    label: const Text('Start'),
                    style: FilledButton.styleFrom(
                      minimumSize: const Size(0, 48),
                    ),
                  ),
                ),
                const SizedBox(width: 16),
                Expanded(
                  child: OutlinedButton.icon(
                    onPressed: stepProvider.isTracking
                        ? () => stepProvider.stopTracking(_currentSensorSteps)
                        : null,
                    icon: const Icon(Icons.stop),
                    label: const Text('Stop'),
                    style: OutlinedButton.styleFrom(
                      minimumSize: const Size(0, 48),
                    ),
                  ),
                ),
              ],
            ),
            const SizedBox(height: 24),
          ],
        ),
      ),
    );
  }
}

<?php

namespace App\Form;

use Symfony\Component\Form\AbstractType;
use Symfony\Component\Form\Extension\Core\Type\ChoiceType;
use Symfony\Component\Form\Extension\Core\Type\IntegerType;
use Symfony\Component\Form\FormBuilderInterface;
use Symfony\Component\OptionsResolver\OptionsResolver;
use Symfony\Component\Validator\Constraints\Range;

final class QuestionnaireType extends AbstractType
{
    private const QUESTIONS = [
        'stressExperience' => 'À quel point vous sentez-vous stressé(e) ?',
        'anxietyTension' => 'Anxiété ou tension',
        'sleepProblems' => 'Problèmes de sommeil',
        'restlessness' => 'Agitation ou nervosité',
        'headaches' => 'Maux de tête',
        'irritability' => 'Irritabilité',
        'concentrationProblems' => 'Difficultés de concentration',
        'sadnessLowMood' => 'Tristesse ou moral bas',
        'healthIssues' => 'Problèmes de santé',
        'lonelinessIsolation' => 'Solitude ou isolement',
        'academicOverload' => 'Surcharge d’études',
        'peerCompetition' => 'Compétition entre camarades',
        'relationshipStress' => 'Stress relationnel',
        'workEnvironment' => 'Environnement de travail stressant',
        'lackRelaxationTime' => 'Manque de temps de détente',
        'homeEnvironment' => 'Environnement familial stressant',
        'classAttendance' => 'Assiduité en cours',
        'weightChanges' => 'Changements de poids',
    ];

    public function buildForm(FormBuilderInterface $builder, array $options): void
    {
        $builder
            ->add('gender', ChoiceType::class, [
                'label' => 'Genre (facultatif)',
                'required' => false,
                'placeholder' => 'Je préfère ne pas préciser',
                'choices' => ['Femme' => 'FEMME', 'Homme' => 'HOMME'],
            ])
            ->add('age', IntegerType::class, [
                'label' => 'Âge (facultatif)',
                'required' => false,
                'empty_data' => null,
                'constraints' => [new Range(min: 10, max: 100)],
            ]);

        foreach (self::QUESTIONS as $name => $label) {
            $builder->add($name, ChoiceType::class, [
                'label' => $label,
                'choices' => ['1 — Jamais / pas du tout' => 1, '2 — Rarement' => 2, '3 — Parfois' => 3, '4 — Souvent' => 4, '5 — Très souvent / beaucoup' => 5],
                'placeholder' => 'Choisir une réponse',
            ]);
        }
    }

    public function configureOptions(OptionsResolver $resolver): void
    {
        $resolver->setDefaults(['csrf_protection' => true]);
    }
}
